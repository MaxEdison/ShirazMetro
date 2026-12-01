package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import kotlin.math.max

@Composable
fun AmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val lineColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ShirazMetroColors.Background)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val maxDim = max(w, h)

                val topWashCenter = Offset(w * 0.5f, -h * 0.05f)
                val topWashRadius = maxDim * 0.75f
                val topWashBrush = Brush.radialGradient(
                    colors = listOf(
                        ShirazMetroColors.Brand.copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    center = topWashCenter,
                    radius = topWashRadius,
                )

                val orb1Center = Offset(w * 0.88f, h * 0.08f)
                val orb1Radius = maxDim * 0.48f
                val orb1Brush = Brush.radialGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.24f),
                        lineColor.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = orb1Center,
                    radius = orb1Radius,
                )

                val orb2Center = Offset(w * 0.12f, h * 0.88f)
                val orb2Radius = maxDim * 0.48f
                val orb2Brush = Brush.radialGradient(
                    colors = listOf(
                        ShirazMetroColors.Brand.copy(alpha = 0.20f),
                        ShirazMetroColors.Brand.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = orb2Center,
                    radius = orb2Radius,
                )

                val orb3Center = Offset(w * 0.28f, h * 0.40f)
                val orb3Radius = maxDim * 0.34f
                val orb3Brush = Brush.radialGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = orb3Center,
                    radius = orb3Radius,
                )

                onDrawBehind {
                    drawCircle(brush = topWashBrush, radius = topWashRadius, center = topWashCenter)
                    drawCircle(brush = orb1Brush, radius = orb1Radius, center = orb1Center)
                    drawCircle(brush = orb2Brush, radius = orb2Radius, center = orb2Center)
                    drawCircle(brush = orb3Brush, radius = orb3Radius, center = orb3Center)
                }
            },
        content = content,
    )
}
