package com.alirahimi.shirazmetro.feature.schedule.domain

data class TrainSlot(
    val departure: String,
    val arrival: String,
)

data class ScheduleQuery(
    val line: MetroLine,
    val startStation: String,
    val destinationStation: String,
    val isHoliday: Boolean,
) {
    fun cacheKey(): String = "${line.apiKey}|$startStation|$destinationStation|$isHoliday"
}

data class TripSchedule(
    val query: ScheduleQuery,
    val slots: List<TrainSlot>,
    val isFromCache: Boolean = false,
    val cachedAtEpochMillis: Long? = null,
)
