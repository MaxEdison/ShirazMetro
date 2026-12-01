package com.alirahimi.shirazmetro.feature.schedule.domain

data class LineStations(
    val line: MetroLine,
    val stations: List<String>,
    val intervalMinutes: Int?,
    val lastUpdate: String?,
)

data class MetroNetwork(
    val lines: Map<MetroLine, LineStations>,
    val isFromCache: Boolean = false,
) {
    fun stationsFor(line: MetroLine): LineStations? = lines[line]
}
