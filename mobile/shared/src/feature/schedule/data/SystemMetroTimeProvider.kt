package com.alirahimi.shirazmetro.feature.schedule.data

import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class SystemMetroTimeProvider : MetroTimeProvider {

    override fun currentMinutesOfDay(): Int {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        return now.hour * 60 + now.minute
    }

    override fun isFriday(): Boolean {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        return now.dayOfWeek == DayOfWeek.FRIDAY
    }

    override fun currentEpochMillis(): Long {
        return Clock.System.now().toEpochMilliseconds()
    }
}
