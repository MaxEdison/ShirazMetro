package com.alirahimi.shirazmetro.feature.schedule.presentation

import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine

sealed interface ScheduleAction {
    data object OnRetryStations : ScheduleAction
    data class OnSelectLine(val line: MetroLine) : ScheduleAction
    data class OnOpenStationPicker(val target: StationPickerTarget) : ScheduleAction
    data object OnDismissStationPicker : ScheduleAction
    data class OnStationSearchChange(val query: String) : ScheduleAction
    data class OnSelectStation(val station: String) : ScheduleAction
    data object OnSwapStations : ScheduleAction
    data class OnToggleHoliday(val isHoliday: Boolean) : ScheduleAction
    data object OnCalculateClick : ScheduleAction
    data class OnToggleOnlyUpcoming(val onlyUpcoming: Boolean) : ScheduleAction
    data object OnScreenResumed : ScheduleAction
}
