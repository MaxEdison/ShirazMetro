package com.alirahimi.shirazmetro.feature.schedule.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StationsResponseDto(
    @SerialName("line1") val line1: LineStationsDto? = null,
    @SerialName("line2") val line2: LineStationsDto? = null,
)

@Serializable
data class LineStationsDto(
    @SerialName("stations") val stations: List<String> = emptyList(),
    @SerialName("interval_time") val intervalTime: Int? = null,
    @SerialName("last_update") val lastUpdate: String? = null,
)

@Serializable
data class ScheduleResponseDto(
    @SerialName("startStation") val startStation: String = "",
    @SerialName("destinationStation") val destinationStation: String = "",
    @SerialName("schedule") val schedule: List<TrainSlotDto> = emptyList(),
)

@Serializable
data class TrainSlotDto(
    @SerialName("departure") val departure: String,
    @SerialName("arrival") val arrival: String,
)

@Serializable
data class CachedScheduleEntryDto(
    val lineKey: String,
    val startStation: String,
    val destinationStation: String,
    val isHoliday: Boolean,
    val slots: List<TrainSlotDto>,
    val cachedAtEpochMillis: Long,
)

@Serializable
data class SavedSelectionDto(
    val lineKey: String = "line1",
    val startStation: String = "",
    val destinationStation: String = "",
)
