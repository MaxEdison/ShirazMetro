package com.alirahimi.shirazmetro.feature.schedule.domain

object ScheduleCalculator {
    const val DEFAULT_NEAR_MINUTES = 2
    private const val MINUTES_IN_DAY = 24 * 60

    fun toMinutes(time: String): Int {
        val parts = time.trim().split(":")
        val hours = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minutes = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return hours * 60 + minutes
    }

    fun durationBetween(departure: String, arrival: String): Int {
        var diff = toMinutes(arrival) - toMinutes(departure)
        if (diff < 0) {
            diff += MINUTES_IN_DAY
        }
        return diff
    }

    fun evaluate(
        slots: List<TrainSlot>,
        nowMinutes: Int,
        nearMinutes: Int = DEFAULT_NEAR_MINUTES,
    ): EvaluatedSchedule {
        var nextTrainFound: EvaluatedTrain? = null
        var upcomingCount = 0

        val trains = slots.mapIndexed { index, slot ->
            val departureMinutes = toMinutes(slot.departure)
            val diff = departureMinutes - nowMinutes
            val isPast = diff < 0
            val isNext = !isPast && nextTrainFound == null
            val isNear = isNext && diff <= nearMinutes

            val status = when {
                isPast -> TrainStatus.PAST
                isNear -> TrainStatus.ARRIVING_SOON
                isNext -> TrainStatus.NEXT
                else -> TrainStatus.UPCOMING
            }

            if (!isPast) {
                upcomingCount++
            }

            val evaluated = EvaluatedTrain(
                index = index,
                slot = slot,
                departureMinutes = departureMinutes,
                durationMinutes = durationBetween(slot.departure, slot.arrival),
                status = status,
                minutesUntilDeparture = diff,
            )

            if (isNext) {
                nextTrainFound = evaluated
            }

            evaluated
        }

        return EvaluatedSchedule(
            trains = trains,
            nextTrain = nextTrainFound,
            totalCount = trains.size,
            upcomingCount = upcomingCount,
        )
    }
}
