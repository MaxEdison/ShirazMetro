package com.alirahimi.shirazmetro.feature.schedule.presentation

import androidx.compose.runtime.Stable
import com.alirahimi.shirazmetro.core.presentation.UiText
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine

@Stable
sealed interface ResultsPhase {
    data object Empty : ResultsPhase
    data object Loading : ResultsPhase
    data class Error(val message: UiText) : ResultsPhase
    data object NoService : ResultsPhase

    @Stable
    data class Loaded(
        val startStation: String,
        val destinationStation: String,
        val line: MetroLine,
        val isHoliday: Boolean,
        val isFromCache: Boolean,
        val nextTrainSummary: NextTrainSummaryUi?,
        val totalCountText: String,
        val upcomingCountText: String,
        val trains: List<TrainSlotUi>,
        val nextTrainVisibleIndex: Int?,
    ) : ResultsPhase
}

@Stable
data class ScheduleState(
    val selectedLine: MetroLine = MetroLine.LINE_1,
    val availableStations: List<String> = emptyList(),
    val filteredStations: List<String> = emptyList(),
    val lineMetaText: String = "",
    val isStationsLoading: Boolean = true,
    val isStationsFromCache: Boolean = false,
    val stationsError: UiText? = null,
    val startStation: String = "",
    val destinationStation: String = "",
    val isHoliday: Boolean = false,
    val onlyUpcoming: Boolean = false,
    val swapAnimationTrigger: Int = 0,
    val activePicker: StationPickerTarget? = null,
    val stationSearchQuery: String = "",
    val resultsPhase: ResultsPhase = ResultsPhase.Empty,
) {
    val isSameStationError: Boolean
        get() = startStation.isNotEmpty() && startStation == destinationStation

    val canCalculate: Boolean
        get() = !isStationsLoading &&
                availableStations.isNotEmpty() &&
                startStation.isNotEmpty() &&
                destinationStation.isNotEmpty() &&
                !isSameStationError &&
                resultsPhase !is ResultsPhase.Loading

    val isCalculating: Boolean
        get() = resultsPhase is ResultsPhase.Loading
}
