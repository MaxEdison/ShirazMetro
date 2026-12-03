package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val MellowEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun MellowEntrance(
    key: Any,
    delayMillis: Int = 0,
    durationMillis: Int = 460,
    slideOffsetDp: Dp = 18.dp,
    initialScale: Float = 0.97f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress = remember(key) { Animatable(0f) }

    LaunchedEffect(key) {
        if (delayMillis > 0) {
            delay(delayMillis.toLong())
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMillis,
                easing = MellowEaseOut,
            ),
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val value = progress.value
            alpha = value
            translationY = (1f - value) * slideOffsetDp.toPx()
            val scale = initialScale + (1f - initialScale) * value
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}
