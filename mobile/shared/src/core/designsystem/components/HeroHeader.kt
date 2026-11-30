package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroTheme
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.app_title
import com.alirahimi.shirazmetro.resources.cd_app_logo
import com.alirahimi.shirazmetro.resources.hero_subtitle
import com.alirahimi.shirazmetro.resources.logo_icon
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HeroHeader(
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "heroBadgeFloat")
    val floatOffsetPx by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (compact) -8f else -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatY",
    )

    val badgeSize = if (compact) 56.dp else 72.dp
    val logoSize = if (compact) 34.dp else 44.dp
    val badgeShape = RoundedCornerShape(if (compact) 18.dp else 22.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer { translationY = floatOffsetPx }
                .size(badgeSize)
                .shadow(
                    elevation = 16.dp,
                    shape = badgeShape,
                    ambientColor = lineColor.copy(alpha = 0.45f),
                    spotColor = lineColor.copy(alpha = 0.45f),
                )
                .clip(badgeShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.28f),
                            ShirazMetroColors.Brand.copy(alpha = 0.20f),
                        ),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = ShirazMetroColors.BorderStrong,
                    shape = badgeShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_icon),
                contentDescription = stringResource(Res.string.cd_app_logo),
                modifier = Modifier.size(logoSize),
            )
        }

        Spacer(modifier = Modifier.height(if (compact) 10.dp else 14.dp))

        Text(
            text = stringResource(Res.string.app_title),
            style = (if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium).merge(
                TextStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            lineColor,
                            ShirazMetroColors.Brand,
                            Color.White,
                        ),
                    ),
                ),
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(Res.string.hero_subtitle),
            style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            color = ShirazMetroColors.TextMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview
@Composable
private fun HeroHeaderPreview() {
    ShirazMetroTheme {
        AmbientBackground {
            HeroHeader()
        }
    }
}
