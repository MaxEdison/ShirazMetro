package com.alirahimi.shirazmetro.feature.schedule.data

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

        val result = repository.getStations()

        assertThat(result).isInstanceOf<Result.Success<MetroNetwork>>()
        val network = (result as Result.Success).data
        assertThat(network.isFromCache).isFalse()
        assertThat(local.cachedStations?.lines).isEqualTo(sampleNetwork.lines)
    }

    @Test
    fun `falls back to cached stations when offline`() = runTest {
        val remote = FakeMetroRemoteDataSource(
            stationsResult = Result.Error(DataError.Network.NO_INTERNET),
        )
        val local = FakeMetroLocalDataSource(cachedStations = sampleNetwork.copy(isFromCache = true))
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        val result = repository.getStations()

        assertThat(result).isInstanceOf<Result.Success<MetroNetwork>>()
        assertThat((result as Result.Success).data.isFromCache).isTrue()
    }

    @Test
    fun `returns network error when offline and no stations cached`() = runTest {
        val remote = FakeMetroRemoteDataSource(
            stationsResult = Result.Error(DataError.Network.NO_INTERNET),
        )
        val local = FakeMetroLocalDataSource()
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider())

        val result = repository.getStations()

        assertThat(result).isEqualTo(Result.Error(DataError.Network.NO_INTERNET))
    }

    @Test
    fun `caches schedule on success and serves it when offline`() = runTest {
        val remote = FakeMetroRemoteDataSource(scheduleResult = Result.Success(sampleSchedule))
        val local = FakeMetroLocalDataSource()
        val repository = OfflineFirstMetroRepository(remote, local, FakeMetroTimeProvider(epochMillis = 9_999L))

        val onlineResult = repository.getSchedule(sampleQuery)
        assertThat(onlineResult).isInstanceOf<Result.Success<TripSchedule>>()
        assertThat((onlineResult as Result.Success).data.isFromCache).isFalse()
        assertThat(onlineResult.data.cachedAtEpochMillis).isEqualTo(9_999L)

        remote.scheduleResult = Result.Error(DataError.Network.NO_INTERNET)
        val offlineResult = repository.getSchedule(sampleQuery)
        assertThat(offlineResult).isInstanceOf<Result.Success<TripSchedule>>()
        assertThat((offlineResult as Result.Success).data.isFromCache).isTrue()
        assertThat(offlineResult.data.slots).isEqualTo(sampleSchedule.slots)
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
