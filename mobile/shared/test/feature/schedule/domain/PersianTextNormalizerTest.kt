package com.alirahimi.shirazmetro.feature.schedule.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlin.test.Test

class PersianTextNormalizerTest {

    @Test
    fun `normalizes Arabic yeh and kaf to Persian`() {
        assertThat(PersianTextNormalizer.normalize("وكيل الرعايا")).isEqualTo("وکیل الرعایا")
    }

    @Test
    fun `collapses zero width non joiner and repeated whitespace`() {
        assertThat(PersianTextNormalizer.normalize("میرزای\u200Cشیرازی")).isEqualTo("میرزای شیرازی")
        assertThat(PersianTextNormalizer.normalize("  شهید   مطهری ")).isEqualTo("شهید مطهری")
    }

    @Test
    fun `matches Persian station names regardless of Arabic letters or ZWNJ`() {
        assertThat(PersianTextNormalizer.matches("میرزای\u200Cشیرازی", "ميرزاي شيرازي")).isTrue()
        assertThat(PersianTextNormalizer.matches("وکیل الرعایا", "وكيل")).isTrue()
        assertThat(PersianTextNormalizer.matches("نمازی", "")).isTrue()
        assertThat(PersianTextNormalizer.matches("نمازی", "احسان")).isFalse()
    }
}
