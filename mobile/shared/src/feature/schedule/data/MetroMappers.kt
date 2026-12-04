package com.alirahimi.shirazmetro.feature.schedule.data

import com.alirahimi.shirazmetro.feature.schedule.domain.LineStations
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.SavedSelection
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainSlot
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule

fun LineStationsDto.toLineStations(line: MetroLine): LineStations {
    val cleanUpdate = lastUpdate
        ?.trim()
        ?.takeIf { it.isNotEmpty() && !it.equals("Unknown", ignoreCase = true) }
    return LineStations(
        line = line,
        stations = stations,
        intervalMinutes = intervalTime,
        lastUpdate = cleanUpdate,
    )
}

fun StationsResponseDto.toMetroNetwork(isFromCache: Boolean = false): MetroNetwork {
    val lines = buildMap {
        line1?.let { put(MetroLine.LINE_1, it.toLineStations(MetroLine.LINE_1)) }
        line2?.let { put(MetroLine.LINE_2, it.toLineStations(MetroLine.LINE_2)) }
    }
    return MetroNetwork(
        lines = lines,
        isFromCache = isFromCache,
    )
}

fun MetroNetwork.toStationsResponseDto(): StationsResponseDto {
    return StationsResponseDto(
        line1 = lines[MetroLine.LINE_1]?.toDto(),
        line2 = lines[MetroLine.LINE_2]?.toDto(),
    )
}

private fun LineStations.toDto(): LineStationsDto {
    return LineStationsDto(
        stations = stations,
        intervalTime = intervalMinutes,
        lastUpdate = lastUpdate,
    )
}

fun TrainSlotDto.toTrainSlot(): TrainSlot = TrainSlot(
    departure = departure,
    arrival = arrival,
)

fun TrainSlot.toTrainSlotDto(): TrainSlotDto = TrainSlotDto(
    departure = departure,
    arrival = arrival,
)

fun ScheduleResponseDto.toTripSchedule(
    query: ScheduleQuery,
    isFromCache: Boolean = false,
    cachedAtEpochMillis: Long? = null,
): TripSchedule {
    return TripSchedule(
        query = query,
        slots = schedule.map { it.toTrainSlot() },
        isFromCache = isFromCache,
        cachedAtEpochMillis = cachedAtEpochMillis,
    )
}

fun TripSchedule.toCachedEntryDto(fallbackEpochMillis: Long): CachedScheduleEntryDto {
    return CachedScheduleEntryDto(
        lineKey = query.line.apiKey,
        startStation = query.startStation,
        destinationStation = query.destinationStation,
        isHoliday = query.isHoliday,
        slots = slots.map { it.toTrainSlotDto() },
        cachedAtEpochMillis = cachedAtEpochMillis ?: fallbackEpochMillis,
    )
}

fun CachedScheduleEntryDto.toTripSchedule(): TripSchedule {
    return TripSchedule(
        query = ScheduleQuery(
            line = MetroLine.fromApiKey(lineKey),
            startStation = startStation,
            destinationStation = destinationStation,
            isHoliday = isHoliday,
        ),
        slots = slots.map { it.toTrainSlot() },
        isFromCache = true,
        cachedAtEpochMillis = cachedAtEpochMillis,
    )
}

fun SavedSelectionDto.toSavedSelection(): SavedSelection {
    return SavedSelection(
        line = MetroLine.fromApiKey(lineKey),
        startStation = startStation,
        destinationStation = destinationStation,
    )
}

fun SavedSelection.toSavedSelectionDto(): SavedSelectionDto {
    return SavedSelectionDto(
        lineKey = line.apiKey,
        startStation = startStation,
        destinationStation = destinationStation,
    )
}
