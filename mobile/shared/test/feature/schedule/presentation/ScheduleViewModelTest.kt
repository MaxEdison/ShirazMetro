package com.alirahimi.shirazmetro.feature.schedule.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.feature.schedule.domain.LineStations
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRepository
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import com.alirahimi.shirazmetro.feature.schedule.domain.SavedSelection
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleCalculator
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainSlot
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainStatus
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val sampleNetwork = MetroNetwork(
        lines = mapOf(
            MetroLine.LINE_1 to LineStations(
                line = MetroLine.LINE_1,
                stations = listOf("نمازی", "زندیه", "میرزای\u200Cشیرازی", "احسان"),
                intervalMinutes = 15,
                lastUpdate = "1405/06/03",
            ),
            MetroLine.LINE_2 to LineStations(
                line = MetroLine.LINE_2,
                stations = listOf("قهرمانان", "بسیج", "امام حسین"),
                intervalMinutes = 40,
                lastUpdate = null,
            ),
        ),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads stations and restores valid saved selection on init`() = runTest {
        val repository = FakeMetroRepository(
            stationsFlow = flowOf(Result.Success(sampleNetwork)),
            savedSelection = SavedSelection(
                line = MetroLine.LINE_1,
                startStation = "نمازی",
                destinationStation = "احسان",
            ),
        )

        val viewModel = ScheduleViewModel(
            repository = repository,
            timeProvider = FakeTimeProvider(friday = true),
            refreshIntervalMillis = 0L,
        )

        val state = viewModel.state.value
        assertThat(state.isStationsLoading).isFalse()
        assertThat(state.isHoliday).isTrue()
        assertThat(state.startStation).isEqualTo("نمازی")
        assertThat(state.destinationStation).isEqualTo("احسان")
        assertThat(state.canCalculate).isTrue()
        assertThat(state.lineMetaText).isEqualTo("فاصله حرکت: هر ۱۵ دقیقه  ·  آخرین بروزرسانی: ۱۴۰۵/۰۶/۰۳")
    }

    @Test
    fun `filters stations using Persian and Arabic normalization`() = runTest {
        val repository = FakeMetroRepository(stationsFlow = flowOf(Result.Success(sampleNetwork)))
        val viewModel = ScheduleViewModel(repository, FakeTimeProvider(), refreshIntervalMillis = 0L)

        viewModel.onAction(ScheduleAction.OnOpenStationPicker(StationPickerTarget.START))
        viewModel.onAction(ScheduleAction.OnStationSearchChange("ميرزاي شيرازي"))

        assertThat(viewModel.state.value.filteredStations).containsExactly("میرزای\u200Cشیرازی")
    }

    @Test
    fun `prevents calculation when start and destination are identical`() = runTest {
        val repository = FakeMetroRepository(stationsFlow = flowOf(Result.Success(sampleNetwork)))
        val viewModel = ScheduleViewModel(repository, FakeTimeProvider(), refreshIntervalMillis = 0L)

        viewModel.onAction(ScheduleAction.OnOpenStationPicker(StationPickerTarget.START))
        viewModel.onAction(ScheduleAction.OnSelectStation("نمازی"))
        viewModel.onAction(ScheduleAction.OnOpenStationPicker(StationPickerTarget.DESTINATION))
        viewModel.onAction(ScheduleAction.OnSelectStation("نمازی"))

        assertThat(viewModel.state.value.isSameStationError).isTrue()
        assertThat(viewModel.state.value.canCalculate).isFalse()
    }

    @Test
    fun `swaps stations and increments animation trigger`() = runTest {
        val repository = FakeMetroRepository(
            stationsFlow = flowOf(Result.Success(sampleNetwork)),
            savedSelection = SavedSelection(MetroLine.LINE_1, "نمازی", "احسان"),
        )
        val viewModel = ScheduleViewModel(repository, FakeTimeProvider(), refreshIntervalMillis = 0L)

        viewModel.onAction(ScheduleAction.OnSwapStations)

        val state = viewModel.state.value
        assertThat(state.startStation).isEqualTo("احسان")
        assertThat(state.destinationStation).isEqualTo("نمازی")
        assertThat(state.swapAnimationTrigger).isEqualTo(1)
        assertThat(repository.savedSelection.startStation).isEqualTo("احسان")
    }

    @Test
    fun `shows only upcoming trains starting from next train and scrolls once on cache plus sync`() = runTest {
        val query = ScheduleQuery(MetroLine.LINE_1, "نمازی", "احسان", isHoliday = false)
        val cachedSchedule = TripSchedule(
            query = query,
            slots = listOf(
                TrainSlot("08:00", "08:19"),
                TrainSlot("08:15", "08:34"),
                TrainSlot("08:30", "08:49"),
            ),
            isFromCache = true,
        )
        val freshSchedule = cachedSchedule.copy(isFromCache = false)
        val repository = FakeMetroRepository(
            stationsFlow = flowOf(Result.Success(sampleNetwork)),
            savedSelection = SavedSelection(MetroLine.LINE_1, "نمازی", "احسان"),
            scheduleFlow = flowOf(Result.Success(cachedSchedule), Result.Success(freshSchedule)),
        )
        val viewModel = ScheduleViewModel(
            repository = repository,
            timeProvider = FakeTimeProvider(minutesOfDay = ScheduleCalculator.toMinutes("08:14")),
            refreshIntervalMillis = 0L,
            minLoadingRevealMillis = 0L,
        )

        viewModel.events.test {
            viewModel.onAction(ScheduleAction.OnCalculateClick)
            assertThat(awaitItem()).isEqualTo(ScheduleEvent.ScrollToResults)
            expectNoEvents()
        }

        val loaded = viewModel.state.value.resultsPhase
        assertThat(loaded).isInstanceOf<ResultsPhase.Loaded>()
        val phase = loaded as ResultsPhase.Loaded
        assertThat(phase.isFromCache).isFalse()
        assertThat(phase.trains.size).isEqualTo(2)
        assertThat(phase.trains.none { it.status == TrainStatus.PAST }).isTrue()
        assertThat(phase.trains.first().status).isEqualTo(TrainStatus.ARRIVING_SOON)
        assertThat(phase.trains.first().departureText).isEqualTo("۰۸:۱۵")
        assertThat(phase.nextTrainSummary?.isArrivingSoon).isEqualTo(true)
    }

    @Test
    fun `shows error phase when schedule fetch fails`() = runTest {
        val repository = FakeMetroRepository(
            stationsFlow = flowOf(Result.Success(sampleNetwork)),
            savedSelection = SavedSelection(MetroLine.LINE_1, "نمازی", "احسان"),
            scheduleFlow = flowOf(Result.Error(DataError.Network.NO_INTERNET)),
        )
        val viewModel = ScheduleViewModel(
            repository = repository,
            timeProvider = FakeTimeProvider(),
            refreshIntervalMillis = 0L,
            minLoadingRevealMillis = 0L,
        )

        viewModel.onAction(ScheduleAction.OnCalculateClick)

        assertThat(viewModel.state.value.resultsPhase).isInstanceOf<ResultsPhase.Error>()
    }

    @Test
    fun `clears stale results when switching line or holiday`() = runTest {
        val query = ScheduleQuery(MetroLine.LINE_1, "نمازی", "احسان", isHoliday = false)
        val repository = FakeMetroRepository(
            stationsFlow = flowOf(Result.Success(sampleNetwork)),
            savedSelection = SavedSelection(MetroLine.LINE_1, "نمازی", "احسان"),
            scheduleFlow = flowOf(
                Result.Success(
                    TripSchedule(query = query, slots = listOf(TrainSlot("08:15", "08:34"))),
                ),
            ),
        )
        val viewModel = ScheduleViewModel(
            repository = repository,
            timeProvider = FakeTimeProvider(),
            refreshIntervalMillis = 0L,
            minLoadingRevealMillis = 0L,
        )

        viewModel.onAction(ScheduleAction.OnCalculateClick)
        assertThat(viewModel.state.value.resultsPhase).isInstanceOf<ResultsPhase.Loaded>()

        viewModel.onAction(ScheduleAction.OnToggleHoliday(true))
        assertThat(viewModel.state.value.resultsPhase).isEqualTo(ResultsPhase.Empty)

        viewModel.onAction(ScheduleAction.OnSelectLine(MetroLine.LINE_2))
        assertThat(viewModel.state.value.selectedLine).isEqualTo(MetroLine.LINE_2)
        assertThat(viewModel.state.value.startStation).isEqualTo("")
        assertThat(viewModel.state.value.stationsError).isNull()
        assertThat(viewModel.state.value.availableStations).isNotNull()
    }
}

private class FakeMetroRepository(
    var stationsFlow: Flow<Result<MetroNetwork, DataError>> = flowOf(Result.Error(DataError.Network.UNKNOWN)),
    var scheduleFlow: Flow<Result<TripSchedule, DataError>> = flowOf(Result.Error(DataError.Network.UNKNOWN)),
    var savedSelection: SavedSelection = SavedSelection(),
) : MetroRepository {
    override fun getStations(): Flow<Result<MetroNetwork, DataError>> = stationsFlow
    override fun getSchedule(query: ScheduleQuery): Flow<Result<TripSchedule, DataError>> = scheduleFlow
    override suspend fun getSavedSelection(): SavedSelection = savedSelection
    override suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local> {
        savedSelection = selection
        return Result.Success(Unit)
    }
}

private class FakeTimeProvider(
    private val minutesOfDay: Int = 480,
    private val friday: Boolean = false,
    private val epochMillis: Long = 1_000L,
) : MetroTimeProvider {
    override fun currentMinutesOfDay(): Int = minutesOfDay
    override fun isFriday(): Boolean = friday
    override fun currentEpochMillis(): Long = epochMillis
}
