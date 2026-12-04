package com.alirahimi.shirazmetro.core.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class PersianFormattersTest {

    @Test
    fun `converts ASCII digits to Persian digits`() {
        assertThat("06:34".toPersianDigits()).isEqualTo("۰۶:۳۴")
        assertThat("1405/06/03".toPersianDigits()).isEqualTo("۱۴۰۵/۰۶/۰۳")
        assertThat(15.toPersianDigits()).isEqualTo("۱۵")
    }

    @Test
    fun `formats durations under an hour`() {
        assertThat(formatDurationPersian(0)).isEqualTo("۰ دقیقه")
        assertThat(formatDurationPersian(19)).isEqualTo("۱۹ دقیقه")
    }

    @Test
    fun `formats durations of an hour or more`() {
        assertThat(formatDurationPersian(60)).isEqualTo("۱ ساعت")
        assertThat(formatDurationPersian(85)).isEqualTo("۱ ساعت و ۲۵ دقیقه")
    }
}
