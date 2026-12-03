package com.alirahimi.shirazmetro.feature.schedule.data

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.feature.schedule.domain.LineStations
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLocalDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRemoteDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import com.alirahimi.shirazmetro.feature.schedule.domain.SavedSelection
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainSlot
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class OfflineFirstMetroRepositoryTest {

    private val sampleNetwork = MetroNetwork(
        lines = mapOf(
            MetroLine.LINE_1 to LineStations(
                line = MetroLine.LINE_1,
                stations = listOf("نمازی", "احسان"),
                intervalMinutes = 15,
                lastUpdate = "1405/06/03",
            ),
        ),
    )

    private val sampleQuery = ScheduleQuery(
        line = MetroLine.LINE_1,
        startStation = "نمازی",
        destinationStation = "احسان",
        isHoliday = false,
    )

    private val sampleSchedule = TripSchedule(
        query = sampleQuery,
        slots = listOf(TrainSlot("06:34", "06:53")),
    )

    @Test
    fun `fetches stations online and caches them locally`() = runTest {
        val remote = FakeMetroRemoteDataSource(stationsResult = Result.Success(sampleNetwork))
        val local = FakeMetroLocalDataSource()
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        repository.getStations().test {
            val first = awaitItem()
            assertThat(first).isInstanceOf<Result.Success<MetroNetwork>>()
            assertThat((first as Result.Success).data.isFromCache).isFalse()
            assertThat(local.cachedStations?.lines).isEqualTo(sampleNetwork.lines)
            awaitComplete()
        }
    }

    @Test
    fun `emits cached stations immediately then refreshes from server`() = runTest {
        val updatedNetwork = sampleNetwork.copy(
            lines = mapOf(
                MetroLine.LINE_1 to LineStations(
                    line = MetroLine.LINE_1,
                    stations = listOf("نمازی", "احسان"),
                    intervalMinutes = 12,
                    lastUpdate = "1405/07/01",
                ),
            ),
        )
        val remote = FakeMetroRemoteDataSource(stationsResult = Result.Success(updatedNetwork))
        val local = FakeMetroLocalDataSource(cachedStations = sampleNetwork.copy(isFromCache = true))
        local.saveSchedule(sampleSchedule)
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        repository.getStations().test {
            val cached = awaitItem() as Result.Success
            assertThat(cached.data.isFromCache).isTrue()

            val fresh = awaitItem() as Result.Success
            assertThat(fresh.data.isFromCache).isFalse()
            assertThat(fresh.data.stationsFor(MetroLine.LINE_1)?.lastUpdate).isEqualTo("1405/07/01")
            assertThat(local.schedulesCleared).isTrue()
            awaitComplete()
        }
    }

    @Test
    fun `emits cached stations and stays silent when offline`() = runTest {
        val remote = FakeMetroRemoteDataSource(
            stationsResult = Result.Error(DataError.Network.NO_INTERNET),
        )
        val local = FakeMetroLocalDataSource(cachedStations = sampleNetwork.copy(isFromCache = true))
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        repository.getStations().test {
            val cached = awaitItem() as Result.Success
            assertThat(cached.data.isFromCache).isTrue()
            awaitComplete()
        }
    }

    @Test
    fun `returns network error when offline and no stations cached`() = runTest {
        val remote = FakeMetroRemoteDataSource(
            stationsResult = Result.Error(DataError.Network.NO_INTERNET),
        )
        val local = FakeMetroLocalDataSource()
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        repository.getStations().test {
            assertThat(awaitItem()).isEqualTo(Result.Error(DataError.Network.NO_INTERNET))
            awaitComplete()
        }
    }

    @Test
    fun `emits cached schedule immediately then updates from server`() = runTest {
        val freshSchedule = sampleSchedule.copy(
            slots = listOf(TrainSlot("06:34", "06:53"), TrainSlot("06:49", "07:08")),
        )
        val remote = FakeMetroRemoteDataSource(scheduleResult = Result.Success(freshSchedule))
        val local = FakeMetroLocalDataSource()
        local.saveSchedule(sampleSchedule)
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider(epochMillis = 9_999L))

        repository.getSchedule(sampleQuery).test {
            val cached = awaitItem() as Result.Success
            assertThat(cached.data.isFromCache).isTrue()
            assertThat(cached.data.slots.size).isEqualTo(1)

            val fresh = awaitItem() as Result.Success
            assertThat(fresh.data.isFromCache).isFalse()
            assertThat(fresh.data.slots.size).isEqualTo(2)
            assertThat(fresh.data.cachedAtEpochMillis).isEqualTo(9_999L)
            awaitComplete()
        }
    }

    @Test
    fun `serves cached schedule when offline`() = runTest {
        val remote = FakeMetroRemoteDataSource(
            scheduleResult = Result.Error(DataError.Network.NO_INTERNET),
        )
        val local = FakeMetroLocalDataSource()
        local.saveSchedule(sampleSchedule)
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        repository.getSchedule(sampleQuery).test {
            val cached = awaitItem() as Result.Success
            assertThat(cached.data.isFromCache).isTrue()
            assertThat(cached.data.slots).isEqualTo(sampleSchedule.slots)
            awaitComplete()
        }
    }

    @Test
    fun `persists and restores saved selection`() = runTest {
        val local = FakeMetroLocalDataSource()
        val repository = OfflineFirstMetroRepository(
            remoteDataSource = FakeMetroRemoteDataSource(),
            localDataSource = local,
            timeProvider = FakeMetroTimeProvider(),
        )
        val selection = SavedSelection(
            line = MetroLine.LINE_2,
            startStation = "قهرمانان",
            destinationStation = "بسیج",
        )

        repository.saveSelection(selection)

        assertThat(repository.getSavedSelection()).isEqualTo(selection)
    }
}

private class FakeMetroRemoteDataSource(
    var stationsResult: Result<MetroNetwork, DataError.Network> = Result.Error(DataError.Network.UNKNOWN),
    var scheduleResult: Result<TripSchedule, DataError.Network> = Result.Error(DataError.Network.UNKNOWN),
) : MetroRemoteDataSource {
    override suspend fun fetchStations(): Result<MetroNetwork, DataError.Network> = stationsResult
    override suspend fun fetchSchedule(query: ScheduleQuery): Result<TripSchedule, DataError.Network> = scheduleResult
}

private class FakeMetroLocalDataSource(
    var cachedStations: MetroNetwork? = null,
) : MetroLocalDataSource {
    private val cachedSchedules = mutableMapOf<String, TripSchedule>()
    private var selection = SavedSelection()
    var schedulesCleared = false

    override suspend fun getCachedStations(): Result<MetroNetwork, DataError.Local> {
        return cachedStations?.let { Result.Success(it.copy(isFromCache = true)) }
            ?: Result.Error(DataError.Local.NOT_FOUND)
    }

    override suspend fun saveStations(network: MetroNetwork): EmptyResult<DataError.Local> {
        cachedStations = network
        return Result.Success(Unit)
    }

    override suspend fun getCachedSchedule(query: ScheduleQuery): Result<TripSchedule, DataError.Local> {
        return cachedSchedules[query.cacheKey()]?.let { Result.Success(it.copy(isFromCache = true)) }
            ?: Result.Error(DataError.Local.NOT_FOUND)
    }

    override suspend fun saveSchedule(schedule: TripSchedule): EmptyResult<DataError.Local> {
        cachedSchedules[schedule.query.cacheKey()] = schedule
        return Result.Success(Unit)
    }

    override suspend fun clearSchedules(): EmptyResult<DataError.Local> {
        cachedSchedules.clear()
        schedulesCleared = true
        return Result.Success(Unit)
    }

    override suspend fun getSavedSelection(): SavedSelection = selection

    override suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local> {
        this.selection = selection
        return Result.Success(Unit)
    }
}

private class FakeMetroTimeProvider(
    private val minutesOfDay: Int = 480,
    private val friday: Boolean = false,
    private val epochMillis: Long = 1_000L,
) : MetroTimeProvider {
    override fun currentMinutesOfDay(): Int = minutesOfDay
    override fun isFriday(): Boolean = friday
    override fun currentEpochMillis(): Long = epochMillis
}
