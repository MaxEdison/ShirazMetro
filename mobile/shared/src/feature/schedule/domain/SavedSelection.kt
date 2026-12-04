package com.alirahimi.shirazmetro.feature.schedule.domain

data class SavedSelection(
    val line: MetroLine = MetroLine.LINE_1,
    val startStation: String = "",
    val destinationStation: String = "",
)
