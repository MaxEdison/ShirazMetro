package com.alirahimi.shirazmetro.feature.schedule.domain

object PersianTextNormalizer {
    private val whitespaceRegex = Regex("[\\u200C\\u200F\\s]+")

    fun normalize(text: String): String {
        return text
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace(whitespaceRegex, " ")
            .trim()
            .lowercase()
    }

    fun matches(candidate: String, query: String): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) return true
        return normalize(candidate).contains(normalizedQuery)
    }
}
