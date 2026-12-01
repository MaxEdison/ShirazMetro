package com.alirahimi.shirazmetro.feature.schedule.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alirahimi.shirazmetro.core.domain.onFailure
import com.alirahimi.shirazmetro.core.domain.onSuccess
import com.alirahimi.shirazmetro.core.presentation.toPersianDigits
import com.alirahimi.shirazmetro.core.presentation.toUiText
import com.alirahimi.shirazmetro.feature.schedule.domain.LineStations
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRepository
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import com.alirahimi.shirazmetro.feature.schedule.domain.PersianTextNormalizer
import com.alirahimi.shirazmetro.feature.schedule.domain.SavedSelection
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleCalculator
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainStatus
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ScheduleViewModel(
    private val repository: MetroRepository,
    private val timeProvider: MetroTimeProvider,
    private val refreshIntervalMillis: Long = DEFAULT_REFRESH_INTERVAL_MS,
) : ViewModel() {

    private val _state = MutableStateFlow(
        ScheduleState(isHoliday = timeProvider.isFriday()),
    )
    val state = _state.asStateFlow()

    private val _events = Channel<ScheduleEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var metroNetwork: MetroNetwork? = null
    private var activeSchedule: TripSchedule? = null
    private var calculateJob: Job? = null
    private var tickerJob: Job? = null

    init {
        loadStations()
    }

    fun onAction(action: ScheduleAction) {
        when (action) {
            is ScheduleAction.OnRetryStations -> loadStations()
            is ScheduleAction.OnSelectLine -> selectLine(action.line)
            is ScheduleAction.OnOpenStationPicker -> openStationPicker(action.target)
            is ScheduleAction.OnDismissStationPicker -> dismissStationPicker()
            is ScheduleAction.OnStationSearchChange -> updateStationSearch(action.query)
            is ScheduleAction.OnSelectStation -> selectStation(action.station)
            is ScheduleAction.OnSwapStations -> swapStations()
            is ScheduleAction.OnToggleHoliday -> toggleHoliday(action.isHoliday)
            is ScheduleAction.OnCalculateClick -> calculateSchedule()
            is ScheduleAction.OnToggleOnlyUpcoming -> toggleOnlyUpcoming(action.onlyUpcoming)
            is ScheduleAction.OnScreenResumed -> refreshEvaluatedSchedule()
        }
    }

    private fun loadStations() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isStationsLoading = true,
                    stationsError = null,
                )
            }
            repository.getStations()
                .onSuccess { network ->
                    metroNetwork = network
                    val saved = repository.getSavedSelection()
                    val resolvedLine = if (network.stationsFor(saved.line) != null) {
                        saved.line
                    } else {
                        MetroLine.LINE_1
                    }
                    applyLine(
                        line = resolvedLine,
                        network = network,
                        restoreStart = saved.startStation,
                        restoreDestination = saved.destinationStation,
                        persist = false,
                    )
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isStationsLoading = false,
                            stationsError = error.toUiText(),
                        )
                    }
                }
        }
    }

    private fun selectLine(line: MetroLine) {
        val network = metroNetwork ?: return
        if (_state.value.selectedLine == line) return
        if (network.stationsFor(line) == null) return

        clearResults()
        applyLine(
            line = line,
            network = network,
            restoreStart = "",
            restoreDestination = "",
            persist = true,
        )
    }

    private fun applyLine(
        line: MetroLine,
        network: MetroNetwork,
        restoreStart: String,
        restoreDestination: String,
        persist: Boolean,
    ) {
        val lineStations = network.stationsFor(line)
        val stations = lineStations?.stations.orEmpty()
        val validStart = restoreStart.takeIf { it in stations }.orEmpty()
        val validDestination = restoreDestination.takeIf { it in stations }.orEmpty()

        _state.update {
            it.copy(
                selectedLine = line,
                availableStations = stations,
                filteredStations = stations,
                lineMetaText = formatLineMeta(lineStations),
                isStationsLoading = false,
                isStationsFromCache = network.isFromCache,
                stationsError = null,
                startStation = validStart,
                destinationStation = validDestination,
                activePicker = null,
                stationSearchQuery = "",
            )
        }

        if (persist) {
            persistSelection(line, validStart, validDestination)
        }
    }

    private fun openStationPicker(target: StationPickerTarget) {
        if (_state.value.availableStations.isEmpty()) return
        _state.update {
            it.copy(
                activePicker = target,
                stationSearchQuery = "",
                filteredStations = it.availableStations,
            )
        }
    }

    private fun dismissStationPicker() {
        _state.update {
            it.copy(
                activePicker = null,
                stationSearchQuery = "",
                filteredStations = it.availableStations,
            )
        }
    }

    private fun updateStationSearch(query: String) {
        _state.update { current ->
            current.copy(
                stationSearchQuery = query,
                filteredStations = current.availableStations.filter { station ->
                    PersianTextNormalizer.matches(station, query)
                },
            )
        }
    }

    private fun selectStation(station: String) {
        val target = _state.value.activePicker ?: return
        _state.update { current ->
            when (target) {
                StationPickerTarget.START -> current.copy(
                    startStation = station,
                    activePicker = null,
                    stationSearchQuery = "",
                    filteredStations = current.availableStations,
                )

                StationPickerTarget.DESTINATION -> current.copy(
                    destinationStation = station,
                    activePicker = null,
                    stationSearchQuery = "",
                    filteredStations = current.availableStations,
                )
            }
        }
        invalidateIfInputsChanged()
        val updated = _state.value
        persistSelection(updated.selectedLine, updated.startStation, updated.destinationStation)
    }

    private fun swapStations() {
        _state.update { current ->
            current.copy(
                startStation = current.destinationStation,
                destinationStation = current.startStation,
                swapAnimationTrigger = current.swapAnimationTrigger + 1,
            )
        }
        invalidateIfInputsChanged()
        val updated = _state.value
        persistSelection(updated.selectedLine, updated.startStation, updated.destinationStation)
    }

    private fun toggleHoliday(isHoliday: Boolean) {
        _state.update { it.copy(isHoliday = isHoliday) }
        invalidateIfInputsChanged()
    }

    private fun calculateSchedule() {
        val current = _state.value
        if (!current.canCalculate) return

        val query = ScheduleQuery(
            line = current.selectedLine,
            startStation = current.startStation,
            destinationStation = current.destinationStation,
            isHoliday = current.isHoliday,
        )

        calculateJob?.cancel()
        stopTicker()

        calculateJob = viewModelScope.launch {
            _state.update { it.copy(resultsPhase = ResultsPhase.Loading) }

            repository.getSchedule(query)
                .onSuccess { tripSchedule ->
                    activeSchedule = tripSchedule
                    if (tripSchedule.slots.isEmpty()) {
                        _state.update { it.copy(resultsPhase = ResultsPhase.NoService) }
                        _events.send(ScheduleEvent.ScrollToResults)
                    } else {
                        val loaded = buildLoadedPhase(
                            schedule = tripSchedule,
                            onlyUpcoming = _state.value.onlyUpcoming,
                        )
                        _state.update { it.copy(resultsPhase = loaded) }
                        startTicker()
                        _events.send(ScheduleEvent.ScrollToResults)
                        loaded.nextTrainVisibleIndex?.let { nextIndex ->
                            _events.send(ScheduleEvent.ScrollToNextTrain(nextIndex))
                        }
                    }
                }
                .onFailure { error ->
                    activeSchedule = null
                    _state.update {
                        it.copy(resultsPhase = ResultsPhase.Error(error.toUiText()))
                    }
                    _events.send(ScheduleEvent.ScrollToResults)
                }
        }
    }

    private fun toggleOnlyUpcoming(onlyUpcoming: Boolean) {
        _state.update { it.copy(onlyUpcoming = onlyUpcoming) }
        val schedule = activeSchedule ?: return
        if (schedule.slots.isEmpty()) return

        val loaded = buildLoadedPhase(schedule = schedule, onlyUpcoming = onlyUpcoming)
        _state.update { it.copy(resultsPhase = loaded) }
        loaded.nextTrainVisibleIndex?.let { nextIndex ->
            viewModelScope.launch {
                _events.send(ScheduleEvent.ScrollToNextTrain(nextIndex))
            }
        }
    }

    private fun refreshEvaluatedSchedule() {
        val schedule = activeSchedule ?: return
        if (schedule.slots.isEmpty()) return
        val loaded = buildLoadedPhase(
            schedule = schedule,
            onlyUpcoming = _state.value.onlyUpcoming,
        )
        _state.update { it.copy(resultsPhase = loaded) }
    }

    private fun buildLoadedPhase(
        schedule: TripSchedule,
        onlyUpcoming: Boolean,
    ): ResultsPhase.Loaded {
        val evaluated = ScheduleCalculator.evaluate(
            slots = schedule.slots,
            nowMinutes = timeProvider.currentMinutesOfDay(),
        )
        val filtered = if (onlyUpcoming) {
            evaluated.trains.filter { it.status != TrainStatus.PAST }
        } else {
            evaluated.trains
        }
        val uiTrains = filtered.map { it.toTrainSlotUi() }
        val nextVisibleIndex = uiTrains.indexOfFirst {
            it.status == TrainStatus.ARRIVING_SOON || it.status == TrainStatus.NEXT
        }.takeIf { it >= 0 }

        return ResultsPhase.Loaded(
            startStation = schedule.query.startStation,
            destinationStation = schedule.query.destinationStation,
            line = schedule.query.line,
            isHoliday = schedule.query.isHoliday,
            isFromCache = schedule.isFromCache,
            nextTrainSummary = evaluated.nextTrain?.toNextTrainSummaryUi(),
            totalCountText = evaluated.totalCount.toPersianDigits(),
            upcomingCountText = evaluated.upcomingCount.toPersianDigits(),
            trains = uiTrains,
            nextTrainVisibleIndex = nextVisibleIndex,
        )
    }

    private fun invalidateIfInputsChanged() {
        val current = _state.value
        val active = activeSchedule
        val currentQuery = ScheduleQuery(
            line = current.selectedLine,
            startStation = current.startStation,
            destinationStation = current.destinationStation,
            isHoliday = current.isHoliday,
        )
        if (active == null || active.query != currentQuery) {
            if (current.resultsPhase !is ResultsPhase.Empty) {
                clearResults()
            }
        }
    }

    private fun clearResults() {
        calculateJob?.cancel()
        calculateJob = null
        stopTicker()
        activeSchedule = null
        _state.update { it.copy(resultsPhase = ResultsPhase.Empty) }
    }

    private fun startTicker() {
        stopTicker()
        if (refreshIntervalMillis <= 0L) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(refreshIntervalMillis)
                refreshEvaluatedSchedule()
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun persistSelection(
        line: MetroLine,
        startStation: String,
        destinationStation: String,
    ) {
        viewModelScope.launch {
            repository.saveSelection(
                SavedSelection(
                    line = line,
                    startStation = startStation,
                    destinationStation = destinationStation,
                ),
            )
        }
    }

    private fun formatLineMeta(lineStations: LineStations?): String {
        if (lineStations == null) return ""
        val parts = buildList {
            lineStations.intervalMinutes?.let {
                add("فاصله حرکت: هر ${it.toPersianDigits()} دقیقه")
            }
            lineStations.lastUpdate?.let {
                add("آخرین بروزرسانی: ${it.toPersianDigits()}")
            }
        }
        return parts.joinToString("  ·  ")
    }

    companion object {
        const val DEFAULT_REFRESH_INTERVAL_MS = 20_000L
    }
}
