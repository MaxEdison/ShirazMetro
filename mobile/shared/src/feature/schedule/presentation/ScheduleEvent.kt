package com.alirahimi.shirazmetro.feature.schedule.presentation

sealed interface ScheduleEvent {
    data object ScrollToResults : ScheduleEvent
}
