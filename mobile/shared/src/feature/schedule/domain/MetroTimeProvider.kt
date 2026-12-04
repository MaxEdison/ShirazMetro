package com.alirahimi.shirazmetro.feature.schedule.domain

interface MetroTimeProvider {
    fun currentMinutesOfDay(): Int
    fun isFriday(): Boolean
    fun currentEpochMillis(): Long
}
