package com.alirahimi.shirazmetro.feature.schedule.presentation

import androidx.compose.runtime.Immutable
import com.alirahimi.shirazmetro.core.presentation.formatDurationPersian
import com.alirahimi.shirazmetro.core.presentation.toPersianDigits
import com.alirahimi.shirazmetro.feature.schedule.domain.EvaluatedTrain
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainStatus

enum class StationPickerTarget {
    START,
    DESTINATION,
}

@Immutable
data class TrainSlotUi(
    val index: Int,
    val departureText: String,
    val arrivalText: String,
    val durationText: String,
    val status: TrainStatus,
)

@Immutable
data class NextTrainSummaryUi(
    val departureText: String,
    val arrivalText: String,
    val durationText: String,
    val countdownText: String?,
    val isRightNow: Boolean,
    val isArrivingSoon: Boolean,
)

fun EvaluatedTrain.toTrainSlotUi(): TrainSlotUi = TrainSlotUi(
    index = index,
    departureText = slot.departure.toPersianDigits(),
    arrivalText = slot.arrival.toPersianDigits(),
    durationText = formatDurationPersian(durationMinutes),
    status = status,
)

fun EvaluatedTrain.toNextTrainSummaryUi(): NextTrainSummaryUi = NextTrainSummaryUi(
    departureText = slot.departure.toPersianDigits(),
    arrivalText = slot.arrival.toPersianDigits(),
    durationText = formatDurationPersian(durationMinutes),
    countdownText = if (minutesUntilDeparture <= 0) {
        null
    } else {
        "${formatDurationPersian(minutesUntilDeparture)} دیگر"
    },
    isRightNow = minutesUntilDeparture <= 0,
    isArrivingSoon = status == TrainStatus.ARRIVING_SOON,
)
