package com.alirahimi.shirazmetro.feature.schedule.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius
import com.alirahimi.shirazmetro.core.designsystem.components.EmptyTrainIllustration
import com.alirahimi.shirazmetro.core.designsystem.components.ShimmerBox
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainStatus
import com.alirahimi.shirazmetro.feature.schedule.presentation.NextTrainSummaryUi
import com.alirahimi.shirazmetro.feature.schedule.presentation.TrainSlotUi
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.arrival_label
import com.alirahimi.shirazmetro.resources.arrival_to_destination
import com.alirahimi.shirazmetro.resources.arriving_soon_badge
import com.alirahimi.shirazmetro.resources.day_holiday
import com.alirahimi.shirazmetro.resources.day_normal
import com.alirahimi.shirazmetro.resources.departure_label
import com.alirahimi.shirazmetro.resources.empty_schedule_subtitle
import com.alirahimi.shirazmetro.resources.empty_schedule_title
import com.alirahimi.shirazmetro.resources.legend_future
import com.alirahimi.shirazmetro.resources.legend_missed
import com.alirahimi.shirazmetro.resources.legend_next
import com.alirahimi.shirazmetro.resources.line_1_label
import com.alirahimi.shirazmetro.resources.line_2_label
import com.alirahimi.shirazmetro.resources.loading_schedule
import com.alirahimi.shirazmetro.resources.next_train_label
import com.alirahimi.shirazmetro.resources.no_more_trains_today
import com.alirahimi.shirazmetro.resources.no_service_today
import com.alirahimi.shirazmetro.resources.only_upcoming_filter
import com.alirahimi.shirazmetro.resources.retry
import com.alirahimi.shirazmetro.resources.right_now
import com.alirahimi.shirazmetro.resources.schedule_load_error_title
import com.alirahimi.shirazmetro.resources.today_label
import com.alirahimi.shirazmetro.resources.trip_duration
import org.jetbrains.compose.resources.stringResource

@Composable
fun EmptyResultsContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmptyTrainIllustration()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.empty_schedule_title),
            style = MaterialTheme.typography.titleLarge,
            color = ShirazMetroColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.empty_schedule_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = ShirazMetroColors.TextMuted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun LoadingResultsContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.loading_schedule),
            style = MaterialTheme.typography.titleMedium,
            color = ShirazMetroColors.TextPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        repeat(5) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                cornerRadius = 14.dp,
            )
        }
    }
}

@Composable
fun ErrorResultsContent(
    startStation: String,
    destinationStation: String,
    line: MetroLine,
    isHoliday: Boolean,
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val retryShape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RouteHeader(
            startStation = startStation,
            destinationStation = destinationStation,
            line = line,
            isHoliday = isHoliday,
            isFromCache = false,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x47000000))
                .border(1.dp, ShirazMetroColors.Border, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(Res.string.schedule_load_error_title),
                style = MaterialTheme.typography.titleMedium,
                color = ShirazMetroColors.TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = ShirazMetroColors.TextMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(retryShape)
                    .background(lineColor.copy(alpha = 0.25f))
                    .border(1.dp, lineColor, retryShape)
                    .clickable(role = Role.Button, onClick = onRetry)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.retry),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
fun NoServiceResultsContent(
    startStation: String,
    destinationStation: String,
    line: MetroLine,
    isHoliday: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RouteHeader(
            startStation = startStation,
            destinationStation = destinationStation,
            line = line,
            isHoliday = isHoliday,
            isFromCache = false,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x47000000))
                .border(1.dp, ShirazMetroColors.Border, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.no_service_today),
                style = MaterialTheme.typography.titleMedium,
                color = ShirazMetroColors.TextPrimary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun RouteHeader(
    startStation: String,
    destinationStation: String,
    line: MetroLine,
    isHoliday: Boolean,
    isFromCache: Boolean,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val lineLabel = when (line) {
        MetroLine.LINE_1 -> stringResource(Res.string.line_1_label)
        MetroLine.LINE_2 -> stringResource(Res.string.line_2_label)
    }
    val dayLabel = if (isHoliday) {
        stringResource(Res.string.day_holiday)
    } else {
        stringResource(Res.string.day_normal)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                append(startStation)
                withStyle(SpanStyle(color = lineColor, fontWeight = FontWeight.Bold)) {
                    append("  ←  ")
                }
                append(destinationStation)
            },
            style = MaterialTheme.typography.titleLarge,
            color = ShirazMetroColors.TextPrimary,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "$lineLabel · $dayLabel",
                style = MaterialTheme.typography.bodySmall,
                color = ShirazMetroColors.TextMuted,
            )
            if (isFromCache) {
                OfflineCachePill()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NextTrainSummaryCard(
    summary: NextTrainSummaryUi?,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(20.dp)
    val isEmpty = summary == null
    val isSoon = summary?.isArrivingSoon == true
    val pulseScale = if (isSoon) {
        val pulseTransition = rememberInfiniteTransition(label = "soonPulse")
        val value by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulseScale",
        )
        value
    } else {
        1f
    }

    val borderColor = if (isEmpty) ShirazMetroColors.Border else lineColor.copy(alpha = 0.42f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x4D000000))
            .drawBehind {
                if (!isEmpty) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.34f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width, 0f),
                            radius = size.width * 1.15f,
                        ),
                    )
                }
            }
            .border(1.dp, borderColor, shape)
            .padding(16.dp),
    ) {
        if (summary == null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(Res.string.today_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = ShirazMetroColors.TextMuted,
                )
                Text(
                    text = stringResource(Res.string.no_more_trains_today),
                    style = MaterialTheme.typography.titleLarge,
                    color = ShirazMetroColors.TextPrimary,
                )
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.next_train_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShirazMetroColors.TextMuted,
                    )
                    Text(
                        text = summary.departureText,
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val pillText = if (summary.isRightNow) {
                        stringResource(Res.string.right_now)
                    } else {
                        summary.countdownText.orEmpty()
                    }
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                if (isSoon) {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                }
                            }
                            .clip(RoundedCornerShape(ShirazMetroRadius.Pill))
                            .background(
                                if (isSoon) ShirazMetroColors.Warn else lineColor.copy(alpha = 0.28f),
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSoon) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isSoon) ShirazMetroColors.WarnOnContainer else Color.White,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    Column {
                        Text(
                            text = stringResource(Res.string.arrival_to_destination),
                            style = MaterialTheme.typography.labelSmall,
                            color = ShirazMetroColors.TextMuted,
                        )
                        Text(
                            text = summary.arrivalText,
                            style = MaterialTheme.typography.titleLarge,
                            color = ShirazMetroColors.TextPrimary,
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(Res.string.trip_duration),
                            style = MaterialTheme.typography.labelSmall,
                            color = ShirazMetroColors.TextMuted,
                        )
                        Text(
                            text = summary.durationText,
                            style = MaterialTheme.typography.titleLarge,
                            color = ShirazMetroColors.TextPrimary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleListHeader(
    totalCountText: String,
    upcomingCountText: String,
    onlyUpcoming: Boolean,
    onToggleOnlyUpcoming: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val chipShape = RoundedCornerShape(ShirazMetroRadius.Pill)
    val chipBackground by animateColorAsState(
        targetValue = if (onlyUpcoming) lineColor.copy(alpha = 0.25f) else Color.Transparent,
        animationSpec = tween(220),
        label = "chipBg",
    )
    val chipBorder by animateColorAsState(
        targetValue = if (onlyUpcoming) lineColor else ShirazMetroColors.BorderStrong,
        animationSpec = tween(220),
        label = "chipBorder",
    )

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$totalCountText سرویس · $upcomingCountText سرویس باقی‌مانده",
            style = MaterialTheme.typography.bodySmall,
            color = ShirazMetroColors.TextMuted,
        )

        Box(
            modifier = Modifier
                .clip(chipShape)
                .background(chipBackground)
                .border(1.dp, chipBorder, chipShape)
                .clickable(role = Role.Checkbox, onClick = { onToggleOnlyUpcoming(!onlyUpcoming) })
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(
                text = stringResource(Res.string.only_upcoming_filter),
                style = MaterialTheme.typography.labelMedium,
                color = if (onlyUpcoming) Color.White else ShirazMetroColors.TextMuted,
            )
        }
    }
}

@Composable
fun ScheduleItemRow(
    item: TrainSlotUi,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(14.dp)

    val isPast = item.status == TrainStatus.PAST
    val isNext = item.status == TrainStatus.NEXT
    val isArrivingSoon = item.status == TrainStatus.ARRIVING_SOON
    val isHighlighted = isNext || isArrivingSoon

    val containerColor = when (item.status) {
        TrainStatus.ARRIVING_SOON -> ShirazMetroColors.WarnSurface
        TrainStatus.NEXT -> lineColor.copy(alpha = 0.16f)
        TrainStatus.UPCOMING -> ShirazMetroColors.OkSurface
        TrainStatus.PAST -> ShirazMetroColors.Surface
    }
    val borderColor = when (item.status) {
        TrainStatus.ARRIVING_SOON -> ShirazMetroColors.Warn
        TrainStatus.NEXT -> lineColor.copy(alpha = 0.7f)
        TrainStatus.UPCOMING -> ShirazMetroColors.OkBorder
        TrainStatus.PAST -> Color.Transparent
    }
    val trackStartColor = when (item.status) {
        TrainStatus.ARRIVING_SOON -> ShirazMetroColors.Warn
        TrainStatus.NEXT -> lineColor
        TrainStatus.UPCOMING -> ShirazMetroColors.Ok.copy(alpha = 0.72f)
        TrainStatus.PAST -> Color.White.copy(alpha = 0.2f)
    }
    val trackEndColor = when (item.status) {
        TrainStatus.ARRIVING_SOON -> ShirazMetroColors.Warn.copy(alpha = 0.3f)
        TrainStatus.NEXT -> lineColor.copy(alpha = 0.3f)
        TrainStatus.UPCOMING -> ShirazMetroColors.Ok.copy(alpha = 0.25f)
        TrainStatus.PAST -> Color.White.copy(alpha = 0.14f)
    }

    val badgeText = when (item.status) {
        TrainStatus.ARRIVING_SOON -> stringResource(Res.string.arriving_soon_badge)
        TrainStatus.NEXT -> stringResource(Res.string.next_train_label)
        else -> null
    }
    val badgeBg = if (isArrivingSoon) ShirazMetroColors.Warn else lineColor
    val badgeTextColor = if (isArrivingSoon) ShirazMetroColors.WarnOnContainer else Color.White

    val timeStyle =
        (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge).copy(
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
            textDecoration = if (isPast) TextDecoration.LineThrough else TextDecoration.None,
        )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (badgeText != null) 8.dp else 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isPast) 0.42f else 1f)
                .clip(shape)
                .background(containerColor)
                .border(1.dp, borderColor, shape)
                .padding(
                    horizontal = if (compact) 10.dp else 14.dp,
                    vertical = if (compact) 11.dp else 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = stringResource(Res.string.departure_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = ShirazMetroColors.TextMuted,
                )
                Text(
                    text = item.departureText,
                    style = timeStyle,
                    color = if (isPast) ShirazMetroColors.TextPrimary else Color.White,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.durationText,
                    style = MaterialTheme.typography.labelSmall,
                    color = ShirazMetroColors.TextMuted,
                    maxLines = 1,
                )

                ScheduleTrackLine(
                    startColor = trackStartColor,
                    endColor = trackEndColor,
                    animateDot = isHighlighted,
                    showActiveDot = isHighlighted,
                    dotColor = if (isArrivingSoon) ShirazMetroColors.Warn else lineColor,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(Res.string.arrival_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = ShirazMetroColors.TextMuted,
                )
                Text(
                    text = item.arrivalText,
                    style = timeStyle,
                    color = if (isPast) ShirazMetroColors.TextPrimary else Color.White,
                )
            }
        }

        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp)
                    .graphicsLayer { translationY = -10.dp.toPx() }
                    .clip(RoundedCornerShape(ShirazMetroRadius.Pill))
                    .background(badgeBg)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeTextColor,
                )
            }
        }
    }
}

@Composable
private fun ScheduleTrackLine(
    startColor: Color,
    endColor: Color,
    animateDot: Boolean,
    showActiveDot: Boolean,
    dotColor: Color,
) {
    val progress = if (animateDot) {
        val transition = rememberInfiniteTransition(label = "trackDot")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "dotProgress",
        )
        value
    } else {
        0.5f
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp),
    ) {
        val cy = size.height / 2f
        val dotRadius = 4.dp.toPx()
        val leftX = dotRadius
        val rightX = (size.width - dotRadius).coerceAtLeast(leftX)

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(endColor, startColor),
                startX = leftX,
                endX = rightX,
            ),
            start = Offset(leftX, cy),
            end = Offset(rightX, cy),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        drawCircle(
            color = ShirazMetroColors.Background,
            radius = dotRadius,
            center = Offset(rightX, cy),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = dotRadius,
            center = Offset(rightX, cy),
            style = Stroke(width = 1.8.dp.toPx()),
        )

        drawCircle(
            color = ShirazMetroColors.Background,
            radius = dotRadius,
            center = Offset(leftX, cy),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = dotRadius,
            center = Offset(leftX, cy),
            style = Stroke(width = 1.8.dp.toPx()),
        )

        if (showActiveDot) {
            val markerX = rightX - (rightX - leftX) * progress
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(markerX, cy),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleLegend(
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendItem(color = lineColor, label = stringResource(Res.string.legend_next))
        LegendItem(color = ShirazMetroColors.Ok, label = stringResource(Res.string.legend_future))
        LegendItem(
            color = Color.White.copy(alpha = 0.3f),
            label = stringResource(Res.string.legend_missed)
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ShirazMetroColors.TextMuted,
        )
    }
}
