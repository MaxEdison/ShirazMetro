package com.alirahimi.shirazmetro.core.designsystem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ScreenSizeClass {
    COMPACT_NARROW,
    COMPACT,
    MEDIUM,
    EXPANDED,
}

@Immutable
data class AdaptiveMetrics(
    val sizeClass: ScreenSizeClass,
    val isTwoPane: Boolean,
    val isShortHeight: Boolean,
    val horizontalPadding: Dp,
    val cardPadding: PaddingValues,
    val sectionSpacing: Dp,
    val maxContentWidth: Dp,
) {
    val isNarrow: Boolean get() = sizeClass == ScreenSizeClass.COMPACT_NARROW
}

fun calculateAdaptiveMetrics(
    maxWidth: Dp,
    maxHeight: Dp,
): AdaptiveMetrics {
    val sizeClass = when {
        maxWidth < 360.dp -> ScreenSizeClass.COMPACT_NARROW
        maxWidth < 600.dp -> ScreenSizeClass.COMPACT
        maxWidth < 840.dp -> ScreenSizeClass.MEDIUM
        else -> ScreenSizeClass.EXPANDED
    }
    val isTwoPane = sizeClass == ScreenSizeClass.EXPANDED
    val isShortHeight = maxHeight < 560.dp

    return AdaptiveMetrics(
        sizeClass = sizeClass,
        isTwoPane = isTwoPane,
        isShortHeight = isShortHeight,
        horizontalPadding = when (sizeClass) {
            ScreenSizeClass.COMPACT_NARROW -> 12.dp
            ScreenSizeClass.COMPACT -> 16.dp
            ScreenSizeClass.MEDIUM -> 24.dp
            ScreenSizeClass.EXPANDED -> 28.dp
        },
        cardPadding = when (sizeClass) {
            ScreenSizeClass.COMPACT_NARROW -> PaddingValues(14.dp)
            ScreenSizeClass.COMPACT -> PaddingValues(18.dp)
            ScreenSizeClass.MEDIUM, ScreenSizeClass.EXPANDED -> PaddingValues(22.dp)
        },
        sectionSpacing = if (sizeClass == ScreenSizeClass.COMPACT_NARROW) 14.dp else 18.dp,
        maxContentWidth = if (isTwoPane) 1080.dp else 560.dp,
    )
}
