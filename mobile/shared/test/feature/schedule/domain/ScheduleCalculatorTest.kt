package com.alirahimi.shirazmetro.feature.schedule.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import kotlin.test.Test

class ScheduleCalculatorTest {

    @Test
    fun `parses HH mm times into minutes since midnight`() {
        assertThat(ScheduleCalculator.toMinutes("00:00")).isEqualTo(0)
        assertThat(ScheduleCalculator.toMinutes("06:34")).isEqualTo(394)
        assertThat(ScheduleCalculator.toMinutes("23:59")).isEqualTo(1439)
    }

    @Test
    fun `calculates trip duration including midnight rollover`() {
        assertThat(ScheduleCalculator.durationBetween("06:34", "06:53")).isEqualTo(19)
        assertThat(ScheduleCalculator.durationBetween("23:50", "00:10")).isEqualTo(20)
    }

    @Test
    fun `classifies past, next, and upcoming trains accurately`() {
        val slots = listOf(
            TrainSlot("08:00", "08:19"),
            TrainSlot("08:15", "08:34"),
            TrainSlot("08:30", "08:49"),
        )

        val evaluated = ScheduleCalculator.evaluate(
            slots = slots,
            nowMinutes = ScheduleCalculator.toMinutes("08:05"),
        )

        assertThat(evaluated.totalCount).isEqualTo(3)
        assertThat(evaluated.upcomingCount).isEqualTo(2)
        assertThat(evaluated.trains.map { it.status }).isEqualTo(
            listOf(TrainStatus.PAST, TrainStatus.NEXT, TrainStatus.UPCOMING),
        )
        assertThat(evaluated.nextTrain?.slot?.departure).isEqualTo("08:15")
        assertThat(evaluated.nextTrain?.minutesUntilDeparture).isEqualTo(10)
    }

    @Test
    fun `marks next train as arriving soon within 2 minutes`() {
        val slots = listOf(
            TrainSlot("08:00", "08:19"),
            TrainSlot("08:15", "08:34"),
            TrainSlot("08:30", "08:49"),
        )

        val evaluated = ScheduleCalculator.evaluate(
            slots = slots,
            nowMinutes = ScheduleCalculator.toMinutes("08:13"),
        )

        assertThat(evaluated.nextTrain?.status).isEqualTo(TrainStatus.ARRIVING_SOON)
        assertThat(evaluated.nextTrain?.minutesUntilDeparture).isEqualTo(2)
    }

    @Test
    fun `returns null nextTrain when all trains have departed`() {
        val slots = listOf(
            TrainSlot("08:00", "08:19"),
            TrainSlot("08:15", "08:34"),
        )

        val evaluated = ScheduleCalculator.evaluate(
            slots = slots,
            nowMinutes = ScheduleCalculator.toMinutes("22:00"),
        )

        assertThat(evaluated.nextTrain).isNull()
        assertThat(evaluated.upcomingCount).isEqualTo(0)
        assertThat(evaluated.trains.all { it.status == TrainStatus.PAST }).isEqualTo(true)
    }
}
