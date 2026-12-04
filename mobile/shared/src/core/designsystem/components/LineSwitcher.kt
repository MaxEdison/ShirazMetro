package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroTheme

@Immutable
data class LineTabItem(
    val label: String,
    val accentColor: Color,
)

@Composable
fun LineSwitcher(
    tabs: List<LineTabItem>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tabs.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    val layoutDirection = LocalLayoutDirection.current
    val activeAccent by animateColorAsState(
        targetValue = tabs[clampedIndex].accentColor,
        animationSpec = tween(durationMillis = 400),
        label = "sliderAccent",
    )
    val animatedIndex by animateFloatAsState(
        targetValue = clampedIndex.toFloat(),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "sliderPosition",
    )

    val containerShape = RoundedCornerShape(ShirazMetroRadius.Medium)
    val sliderShape = RoundedCornerShape(ShirazMetroRadius.Small)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .defaultMinSize(minHeight = 54.dp)
            .clip(containerShape)
            .background(ShirazMetroColors.SurfaceTrack)
            .border(1.dp, ShirazMetroColors.Border, containerShape)
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(1f / tabs.size)
                .fillMaxHeight()
                .graphicsLayer {
                    val directionSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                    translationX = directionSign * size.width * animatedIndex
                }
                .shadow(
                    elevation = 10.dp,
                    shape = sliderShape,
                    ambientColor = activeAccent.copy(alpha = 0.5f),
                    spotColor = activeAccent.copy(alpha = 0.5f),
                )
                .clip(sliderShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            activeAccent,
                            activeAccent.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == clampedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else ShirazMetroColors.TextMuted,
                    animationSpec = tween(durationMillis = 280),
                    label = "tabTextColor",
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else tab.accentColor,
                    animationSpec = tween(durationMillis = 280),
                    label = "tabDotColor",
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .clip(sliderShape)
                        .semantics { selected = isSelected }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelectTab(index) },
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(
                        8.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun LineSwitcherPreview() {
    ShirazMetroTheme {
        AmbientBackground {
            LineSwitcher(
                tabs = listOf(
                    LineTabItem(label = "خط ۱", accentColor = ShirazMetroColors.Line1),
                    LineTabItem(label = "خط ۲", accentColor = ShirazMetroColors.Line2),
                ),
                selectedIndex = 0,
                onSelectTab = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
