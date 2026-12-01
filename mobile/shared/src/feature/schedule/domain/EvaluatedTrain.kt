package com.alirahimi.shirazmetro.feature.schedule.domain

enum class TrainStatus {
    PAST,
    ARRIVING_SOON,
    NEXT,
    UPCOMING,
}

data class EvaluatedTrain(
    val index: Int,
    val slot: TrainSlot,
    val departureMinutes: Int,
    val durationMinutes: Int,
    val status: TrainStatus,
    val minutesUntilDeparture: Int,
)

data class EvaluatedSchedule(
    val trains: List<EvaluatedTrain>,
    val nextTrain: EvaluatedTrain?,
    val totalCount: Int,
    val upcomingCount: Int,
)
