package com.alirahimi.shirazmetro.feature.schedule.domain

enum class MetroLine(val apiKey: String) {
    LINE_1("line1"),
    LINE_2("line2"),
    ;

    companion object {
        fun fromApiKey(key: String?): MetroLine {
            return entries.firstOrNull { it.apiKey == key } ?: LINE_1
        }
    }
}
