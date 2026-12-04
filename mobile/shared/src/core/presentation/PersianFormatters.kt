package com.alirahimi.shirazmetro.core.presentation

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String = buildString(length) {
    for (ch in this@toPersianDigits) {
        if (ch in '0'..'9') {
            append(PERSIAN_DIGITS[ch - '0'])
        } else {
            append(ch)
        }
    }
}

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun formatDurationPersian(totalMinutes: Int): String {
    val safeMinutes = totalMinutes.coerceAtLeast(0)
    if (safeMinutes < 60) {
        return "${safeMinutes.toPersianDigits()} دقیقه"
    }
    val hours = safeMinutes / 60
    val minutes = safeMinutes % 60
    return if (minutes > 0) {
        "${hours.toPersianDigits()} ساعت و ${minutes.toPersianDigits()} دقیقه"
    } else {
        "${hours.toPersianDigits()} ساعت"
    }
}
