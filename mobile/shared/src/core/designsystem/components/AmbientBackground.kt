package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
    val transition = rememberInfiniteTransition(label = "ambientOrbs")

    val driftA by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftA",
    )
    val driftB by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 32_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftB",
    )
    val driftC by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 38_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "driftC",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ShirazMetroColors.Background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val maxDim = max(w, h)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ShirazMetroColors.Brand.copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, -h * 0.05f),
                    radius = maxDim * 0.75f,
                ),
                radius = maxDim * 0.75f,
                center = Offset(w * 0.5f, -h * 0.05f),
            )

            val orb1Center = Offset(
                x = w * (0.95f - 0.16f * driftA),
                y = h * (0.04f + 0.12f * driftA),
            )
            val orb1Radius = maxDim * (0.46f + 0.06f * driftA)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.24f),
                        lineColor.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = orb1Center,
                    radius = orb1Radius,
                ),
                radius = orb1Radius,
                center = orb1Center,
            )

            val orb2Center = Offset(
                x = w * (0.06f + 0.18f * driftB),
                y = h * (0.94f - 0.14f * driftB),
            )
            val orb2Radius = maxDim * (0.48f + 0.04f * driftB)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ShirazMetroColors.Brand.copy(alpha = 0.20f),
                        ShirazMetroColors.Brand.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = orb2Center,
                    radius = orb2Radius,
                ),
                radius = orb2Radius,
                center = orb2Center,
            )

            val orb3Center = Offset(
                x = w * (0.32f - 0.10f * driftC),
                y = h * (0.42f - 0.08f * driftC),
            )
            val orb3Radius = maxDim * (0.34f - 0.04f * driftC)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.11f),
                        Color.Transparent,
                    ),
                    center = orb3Center,
                    radius = orb3Radius,
                ),
                radius = orb3Radius,
                center = orb3Center,
            )
        }

        content()
    }
}
