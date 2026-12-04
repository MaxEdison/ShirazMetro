package com.alirahimi.shirazmetro.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val ShirazMetroShapes = Shapes(
    small = RoundedCornerShape(ShirazMetroRadius.Small),
    medium = RoundedCornerShape(ShirazMetroRadius.Medium),
    large = RoundedCornerShape(ShirazMetroRadius.Large),
)

@Composable
fun ShirazMetroTheme(
    lineAccentColor: Color = ShirazMetroColors.Line1,
    content: @Composable () -> Unit,
) {
    val animatedPrimary by animateColorAsState(
        targetValue = lineAccentColor,
        animationSpec = tween(durationMillis = 450),
        label = "lineAccentColor",
    )

    val colorScheme = darkColorScheme(
        primary = animatedPrimary,
        onPrimary = Color.White,
        primaryContainer = animatedPrimary.copy(alpha = 0.22f),
        onPrimaryContainer = Color.White,
        secondary = ShirazMetroColors.Brand,
        onSecondary = Color(0xFF1A0F2E),
        secondaryContainer = ShirazMetroColors.Brand.copy(alpha = 0.18f),
        onSecondaryContainer = ShirazMetroColors.Brand,
        tertiary = ShirazMetroColors.Ok,
        onTertiary = Color(0xFF042217),
        background = ShirazMetroColors.Background,
        onBackground = ShirazMetroColors.TextPrimary,
        surface = ShirazMetroColors.SurfaceSheet,
        onSurface = ShirazMetroColors.TextPrimary,
        surfaceVariant = ShirazMetroColors.SurfaceElevated,
        onSurfaceVariant = ShirazMetroColors.TextMuted,
        outline = ShirazMetroColors.Border,
        outlineVariant = ShirazMetroColors.BorderStrong,
        error = ShirazMetroColors.Danger,
        onError = Color.White,
        errorContainer = ShirazMetroColors.DangerSurface,
        onErrorContainer = ShirazMetroColors.DangerText,
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = shirazMetroTypography(),
            shapes = ShirazMetroShapes,
            content = content,
        )
    }
}
