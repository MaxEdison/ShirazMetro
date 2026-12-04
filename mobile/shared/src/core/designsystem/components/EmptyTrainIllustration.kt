package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroTheme

@Composable
fun EmptyTrainIllustration(
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "emptyTrainRide")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "trainProgress",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth(0.82f)
            .widthIn(max = 240.dp)
            .aspectRatio(240f / 110f)
            .clipToBounds(),
    ) {
        val sx = size.width / 240f
        val sy = size.height / 110f

        val railY = 82f * sy
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(12f * sx, railY),
            end = Offset(228f * sx, railY),
            strokeWidth = 3f * sy,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f * sx, 9f * sx)),
        )

        val stopXs = listOf(30f, 120f, 210f)
        for (stopX in stopXs) {
            val center = Offset(stopX * sx, railY)
            drawCircle(
                color = ShirazMetroColors.Background,
                radius = 7f * sx,
                center = center,
            )
            drawCircle(
                color = lineColor,
                radius = 7f * sx,
                center = center,
                style = Stroke(width = 3f * sx),
            )
        }

        val trainX = (210f - 290f * progress) * sx
        val alpha = when {
            progress < 0.08f -> progress / 0.08f
            progress > 0.85f -> ((1f - progress) / 0.15f).coerceIn(0f, 1f)
            else -> 1f
        }

        drawRoundRect(
            color = lineColor.copy(alpha = alpha),
            topLeft = Offset(trainX, 34f * sy),
            size = Size(74f * sx, 34f * sy),
            cornerRadius = CornerRadius(12f * sx, 12f * sy),
        )

        val windowXs = listOf(9f, 30f, 51f)
        for (wx in windowXs) {
            drawRoundRect(
                color = ShirazMetroColors.Background.copy(alpha = 0.55f * alpha),
                topLeft = Offset(trainX + wx * sx, 42f * sy),
                size = Size(14f * sx, 12f * sy),
                cornerRadius = CornerRadius(4f * sx, 4f * sy),
            )
        }

        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = 4.5f * sx,
            center = Offset(trainX + 18f * sx, 72f * sy),
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = 4.5f * sx,
            center = Offset(trainX + 56f * sx, 72f * sy),
        )
    }
}

@Preview
@Composable
private fun EmptyTrainIllustrationPreview() {
    ShirazMetroTheme {
        AmbientBackground {
            EmptyTrainIllustration()
        }
    }
}
