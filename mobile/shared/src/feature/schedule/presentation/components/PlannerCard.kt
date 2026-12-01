package com.alirahimi.shirazmetro.feature.schedule.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.AdaptiveMetrics
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius
import com.alirahimi.shirazmetro.core.designsystem.components.GlassCard
import com.alirahimi.shirazmetro.core.designsystem.components.LineSwitcher
import com.alirahimi.shirazmetro.core.designsystem.components.LineTabItem
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.presentation.ScheduleAction
import com.alirahimi.shirazmetro.feature.schedule.presentation.ScheduleState
import com.alirahimi.shirazmetro.feature.schedule.presentation.StationPickerTarget
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.calculate_cta
import com.alirahimi.shirazmetro.resources.cd_swap_stations
import com.alirahimi.shirazmetro.resources.holiday_question
import com.alirahimi.shirazmetro.resources.line_1_label
import com.alirahimi.shirazmetro.resources.line_2_label
import com.alirahimi.shirazmetro.resources.offline_cache_badge
import com.alirahimi.shirazmetro.resources.retry
import com.alirahimi.shirazmetro.resources.station_destination_caption
import com.alirahimi.shirazmetro.resources.station_destination_placeholder
import com.alirahimi.shirazmetro.resources.station_load_error
import com.alirahimi.shirazmetro.resources.station_same_error
import com.alirahimi.shirazmetro.resources.station_start_caption
import com.alirahimi.shirazmetro.resources.station_start_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlannerCard(
    state: ScheduleState,
    metrics: AdaptiveMetrics,
    onAction: (ScheduleAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val stationsEnabled = !state.isStationsLoading && state.availableStations.isNotEmpty()

    GlassCard(
        modifier = modifier,
        contentPadding = metrics.cardPadding,
    ) {
        LineSwitcher(
            tabs = listOf(
                LineTabItem(
                    label = stringResource(Res.string.line_1_label),
                    accentColor = ShirazMetroColors.Line1,
                ),
                LineTabItem(
                    label = stringResource(Res.string.line_2_label),
                    accentColor = ShirazMetroColors.Line2,
                ),
            ),
            selectedIndex = if (state.selectedLine == MetroLine.LINE_1) 0 else 1,
            onSelectTab = { index ->
                val line = if (index == 0) MetroLine.LINE_1 else MetroLine.LINE_2
                onAction(ScheduleAction.OnSelectLine(line))
            },
        )

        if (state.lineMetaText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = state.lineMetaText,
                style = MaterialTheme.typography.bodySmall,
                color = ShirazMetroColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (state.isStationsFromCache) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                OfflineCachePill()
            }
        }

        if (state.stationsError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            StationErrorBanner(
                onRetry = { onAction(ScheduleAction.OnRetryStations) },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (metrics.isNarrow) 8.dp else 10.dp),
        ) {
            RouteRail(
                lineColor = lineColor,
                modifier = Modifier
                    .width(if (metrics.isNarrow) 14.dp else 18.dp)
                    .fillMaxHeight(),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StationSelectField(
                    caption = stringResource(Res.string.station_start_caption),
                    value = state.startStation,
                    placeholder = stringResource(Res.string.station_start_placeholder),
                    enabled = stationsEnabled,
                    isActive = state.activePicker == StationPickerTarget.START,
                    onClick = { onAction(ScheduleAction.OnOpenStationPicker(StationPickerTarget.START)) },
                )

                StationSelectField(
                    caption = stringResource(Res.string.station_destination_caption),
                    value = state.destinationStation,
                    placeholder = stringResource(Res.string.station_destination_placeholder),
                    enabled = stationsEnabled,
                    isActive = state.activePicker == StationPickerTarget.DESTINATION,
                    onClick = { onAction(ScheduleAction.OnOpenStationPicker(StationPickerTarget.DESTINATION)) },
                )
            }

            SwapStationsButton(
                spinTrigger = state.swapAnimationTrigger,
                compact = metrics.isNarrow,
                enabled = stationsEnabled,
                onClick = { onAction(ScheduleAction.OnSwapStations) },
            )
        }

        if (state.isSameStationError) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(Res.string.station_same_error),
                style = MaterialTheme.typography.bodySmall,
                color = ShirazMetroColors.Warn,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(6.dp))
        } else {
            Spacer(modifier = Modifier.height(14.dp))
        }

        HolidayToggleRow(
            checked = state.isHoliday,
            lineColor = lineColor,
            onCheckedChange = { onAction(ScheduleAction.OnToggleHoliday(it)) },
        )

        Spacer(modifier = Modifier.height(14.dp))

        CalculateButton(
            enabled = state.canCalculate,
            isLoading = state.isCalculating,
            lineColor = lineColor,
            onClick = { onAction(ScheduleAction.OnCalculateClick) },
        )
    }
}

@Composable
fun OfflineCachePill(
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Pill)
    Row(
        modifier = modifier
            .clip(shape)
            .background(ShirazMetroColors.WarnSurface)
            .border(1.dp, ShirazMetroColors.Warn.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(ShirazMetroColors.Warn),
        )
        Text(
            text = stringResource(Res.string.offline_cache_badge),
            style = MaterialTheme.typography.labelSmall,
            color = ShirazMetroColors.Warn,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StationErrorBanner(
    onRetry: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val buttonShape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ShirazMetroColors.DangerSurface)
            .border(1.dp, ShirazMetroColors.DangerBorder, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(Res.string.station_load_error),
            style = MaterialTheme.typography.bodySmall,
            color = ShirazMetroColors.DangerText,
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
        )
        Box(
            modifier = Modifier
                .clip(buttonShape)
                .background(ShirazMetroColors.Danger.copy(alpha = 0.25f))
                .clickable(role = Role.Button, onClick = onRetry)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.retry),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun RouteRail(
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "routeRailDash")
    val dashPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dashPhase",
    )

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val topDotY = 27.dp.toPx().coerceAtMost(size.height * 0.28f)
        val bottomDotY = (size.height - 27.dp.toPx()).coerceAtLeast(size.height * 0.72f)
        val dotRadius = 5.dp.toPx()

        if (bottomDotY > topDotY + dotRadius * 2f) {
            drawLine(
                color = lineColor.copy(alpha = 0.85f),
                start = Offset(centerX, topDotY + dotRadius + 4.dp.toPx()),
                end = Offset(centerX, bottomDotY - dotRadius - 4.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(4.dp.toPx(), 5.dp.toPx()),
                    phase = -dashPhase * density,
                ),
            )
        }

        drawCircle(
            color = ShirazMetroColors.Background,
            radius = dotRadius,
            center = Offset(centerX, topDotY),
        )
        drawCircle(
            color = lineColor,
            radius = dotRadius,
            center = Offset(centerX, topDotY),
            style = Stroke(width = 2.6.dp.toPx()),
        )

        drawCircle(
            color = lineColor.copy(alpha = 0.22f),
            radius = dotRadius + 4.5.dp.toPx(),
            center = Offset(centerX, bottomDotY),
        )
        drawCircle(
            color = lineColor,
            radius = dotRadius,
            center = Offset(centerX, bottomDotY),
        )
    }
}

@Composable
private fun StationSelectField(
    caption: String,
    value: String,
    placeholder: String,
    enabled: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Medium)
    val borderColor by animateColorAsState(
        targetValue = if (isActive) ShirazMetroColors.Brand else ShirazMetroColors.Border,
        animationSpec = tween(220),
        label = "stationBorder",
    )
    val hasValue = value.isNotEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .clip(shape)
            .background(ShirazMetroColors.SurfaceInput)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = ShirazMetroColors.TextMuted,
                maxLines = 1,
            )
            Text(
                text = if (hasValue) value else placeholder,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (hasValue) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (hasValue) ShirazMetroColors.TextPrimary else ShirazMetroColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        ChevronIcon(
            color = if (isActive) ShirazMetroColors.Brand else ShirazMetroColors.TextMuted,
            expanded = isActive,
        )
    }
}

@Composable
private fun ChevronIcon(
    color: Color,
    expanded: Boolean,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "chevronRotation",
    )

    Canvas(
        modifier = Modifier
            .size(14.dp)
            .graphicsLayer { rotationZ = rotation },
    ) {
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.34f)
            lineTo(size.width * 0.5f, size.height * 0.68f)
            lineTo(size.width * 0.82f, size.height * 0.34f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun SwapStationsButton(
    spinTrigger: Int,
    compact: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val swapDescription = stringResource(Res.string.cd_swap_stations)
    val rotation by animateFloatAsState(
        targetValue = spinTrigger * 180f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "swapSpin",
    )
    val buttonSize = if (compact) 40.dp else 44.dp

    Box(
        modifier = Modifier
            .size(buttonSize)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(CircleShape)
            .background(ShirazMetroColors.SurfaceElevated)
            .border(1.dp, ShirazMetroColors.BorderStrong, CircleShape)
            .semantics { contentDescription = swapDescription }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = rotation },
        ) {
            val stroke = Stroke(
                width = 1.9.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
            val w = size.width
            val h = size.height

            val downArrow = Path().apply {
                moveTo(w * 0.3f, h * 0.16f)
                lineTo(w * 0.3f, h * 0.84f)
                moveTo(w * 0.15f, h * 0.69f)
                lineTo(w * 0.3f, h * 0.84f)
                lineTo(w * 0.45f, h * 0.69f)
            }
            val upArrow = Path().apply {
                moveTo(w * 0.7f, h * 0.84f)
                lineTo(w * 0.7f, h * 0.16f)
                moveTo(w * 0.55f, h * 0.31f)
                lineTo(w * 0.7f, h * 0.16f)
                lineTo(w * 0.85f, h * 0.31f)
            }
            drawPath(downArrow, color = ShirazMetroColors.TextPrimary, style = stroke)
            drawPath(upArrow, color = ShirazMetroColors.TextPrimary, style = stroke)
        }
    }
}

@Composable
private fun HolidayToggleRow(
    checked: Boolean,
    lineColor: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Medium)
    val trackColor by animateColorAsState(
        targetValue = if (checked) lineColor else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(280),
        label = "holidayTrackColor",
    )
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "holidayThumb",
    )
    val layoutDirection = LocalLayoutDirection.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(Color(0x47000000))
            .border(1.dp, ShirazMetroColors.Border, shape)
            .clickable(role = Role.Switch, onClick = { onCheckedChange(!checked) })
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(Res.string.holiday_question),
            style = MaterialTheme.typography.bodyLarge,
            color = ShirazMetroColors.TextPrimary,
        )

        Box(
            modifier = Modifier
                .width(52.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(trackColor)
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val travelPx = 22.dp.toPx()
                        val sign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                        translationX = sign * travelPx * thumbProgress
                    }
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

@Composable
private fun CalculateButton(
    enabled: Boolean,
    isLoading: Boolean,
    lineColor: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Medium)
    val backgroundModifier = if (enabled || isLoading) {
        Modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = lineColor.copy(alpha = 0.45f),
                spotColor = lineColor.copy(alpha = 0.45f),
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        lineColor,
                        lineColor.copy(alpha = 0.72f),
                    ),
                ),
            )
    } else {
        Modifier
            .clip(shape)
            .background(ShirazMetroColors.SurfaceElevated)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .then(backgroundModifier)
            .clickable(enabled = enabled && !isLoading, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
    ) {
        Text(
            text = stringResource(Res.string.calculate_cta),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (enabled || isLoading) Color.White else ShirazMetroColors.TextMuted,
        )

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.4.dp,
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
            )
        }
    }
}
