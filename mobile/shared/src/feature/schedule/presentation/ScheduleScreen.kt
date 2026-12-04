package com.alirahimi.shirazmetro.feature.schedule.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alirahimi.shirazmetro.core.designsystem.AdaptiveMetrics
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroTheme
import com.alirahimi.shirazmetro.core.designsystem.calculateAdaptiveMetrics
import com.alirahimi.shirazmetro.core.designsystem.components.AmbientBackground
import com.alirahimi.shirazmetro.core.designsystem.components.GlassCard
import com.alirahimi.shirazmetro.core.designsystem.components.HeroHeader
import com.alirahimi.shirazmetro.core.designsystem.components.MellowEntrance
import com.alirahimi.shirazmetro.core.presentation.ObserveAsEvents
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.TrainStatus
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.EmptyResultsContent
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.ErrorResultsContent
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.LoadingResultsContent
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.NextTrainSummaryCard
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.NoServiceResultsContent
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.PlannerCard
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.RouteHeader
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.ScheduleItemRow
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.ScheduleLegend
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.ScheduleListHeader
import com.alirahimi.shirazmetro.feature.schedule.presentation.components.StationPickerSheet
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ScheduleRoot(
    viewModel: ScheduleViewModel = koinViewModel(),
    footerContent: @Composable () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val resultsListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    ObserveResumeLifecycle(
        onResume = { viewModel.onAction(ScheduleAction.OnScreenResumed) },
    )

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ScheduleEvent.ScrollToResults -> {
                coroutineScope.launch {
                    if (listState.layoutInfo.totalItemsCount > 2) {
                        listState.animateScrollToItem(index = 2)
                    }
                    if (resultsListState.layoutInfo.totalItemsCount > 0) {
                        resultsListState.animateScrollToItem(index = 0)
                    }
                }
            }
        }
    }

    ScheduleScreen(
        state = state,
        singlePaneListState = listState,
        twoPaneResultsListState = resultsListState,
        onAction = viewModel::onAction,
        footerContent = footerContent,
    )
}

@Composable
fun ScheduleScreen(
    state: ScheduleState,
    onAction: (ScheduleAction) -> Unit,
    singlePaneListState: LazyListState = rememberLazyListState(),
    twoPaneResultsListState: LazyListState = rememberLazyListState(),
    footerContent: @Composable () -> Unit = {},
) {
    val lineAccent = when (state.selectedLine) {
        MetroLine.LINE_1 -> ShirazMetroColors.Line1
        MetroLine.LINE_2 -> ShirazMetroColors.Line2
    }

    ShirazMetroTheme(lineAccentColor = lineAccent) {
        AmbientBackground {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                val metrics = calculateAdaptiveMetrics(maxWidth = maxWidth, maxHeight = maxHeight)

                if (metrics.isTwoPane) {
                    TwoPaneScheduleLayout(
                        state = state,
                        metrics = metrics,
                        resultsListState = twoPaneResultsListState,
                        onAction = onAction,
                        footerContent = footerContent,
                    )
                } else {
                    SinglePaneScheduleLayout(
                        state = state,
                        metrics = metrics,
                        listState = singlePaneListState,
                        onAction = onAction,
                        footerContent = footerContent,
                    )
                }
            }

            state.activePicker?.let { target ->
                val selected = when (target) {
                    StationPickerTarget.START -> state.startStation
                    StationPickerTarget.DESTINATION -> state.destinationStation
                }
                StationPickerSheet(
                    target = target,
                    stations = state.filteredStations,
                    selectedStation = selected,
                    searchQuery = state.stationSearchQuery,
                    onSearchChange = { onAction(ScheduleAction.OnStationSearchChange(it)) },
                    onSelectStation = { onAction(ScheduleAction.OnSelectStation(it)) },
                    onDismiss = { onAction(ScheduleAction.OnDismissStationPicker) },
                )
            }
        }
    }
}

@Composable
private fun SinglePaneScheduleLayout(
    state: ScheduleState,
    metrics: AdaptiveMetrics,
    listState: LazyListState,
    onAction: (ScheduleAction) -> Unit,
    footerContent: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.maxContentWidth),
            contentPadding = PaddingValues(
                horizontal = metrics.horizontalPadding,
                vertical = if (metrics.isShortHeight) 12.dp else 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing),
        ) {
            item(key = "hero") {
                HeroHeader(compact = metrics.isNarrow || metrics.isShortHeight)
            }

            item(key = "planner") {
                PlannerCard(
                    state = state,
                    metrics = metrics,
                    onAction = onAction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when (val phase = state.resultsPhase) {
                ResultsPhase.Empty -> {
                    item(key = "results_empty") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = metrics.cardPadding,
                        ) {
                            EmptyResultsContent()
                        }
                    }
                }

                ResultsPhase.Loading -> {
                    item(key = "results_loading") {
                        MellowEntrance(
                            key = "results_loading",
                            durationMillis = 240,
                            slideOffsetDp = 10.dp,
                            initialScale = 0.98f,
                        ) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = metrics.cardPadding,
                            ) {
                                LoadingResultsContent()
                            }
                        }
                    }
                }

                is ResultsPhase.Error -> {
                    item(key = "results_error") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = metrics.cardPadding,
                        ) {
                            ErrorResultsContent(
                                startStation = state.startStation,
                                destinationStation = state.destinationStation,
                                line = state.selectedLine,
                                isHoliday = state.isHoliday,
                                errorMessage = phase.message.asString(),
                                onRetry = { onAction(ScheduleAction.OnCalculateClick) },
                            )
                        }
                    }
                }

                ResultsPhase.NoService -> {
                    item(key = "results_no_service") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = metrics.cardPadding,
                        ) {
                            NoServiceResultsContent(
                                startStation = state.startStation,
                                destinationStation = state.destinationStation,
                                line = state.selectedLine,
                                isHoliday = state.isHoliday,
                            )
                        }
                    }
                }

                is ResultsPhase.Loaded -> {
                    item(key = "results_summary") {
                        MellowEntrance(
                            key = "summary_${phase.revealId}",
                            durationMillis = 500,
                            slideOffsetDp = 16.dp,
                            initialScale = 0.96f,
                        ) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = metrics.cardPadding,
                            ) {
                                RouteHeader(
                                    startStation = phase.startStation,
                                    destinationStation = phase.destinationStation,
                                    line = phase.line,
                                    isHoliday = phase.isHoliday,
                                    isFromCache = phase.isFromCache,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                NextTrainSummaryCard(summary = phase.nextTrainSummary)
                                Spacer(modifier = Modifier.height(14.dp))
                                ScheduleListHeader(
                                    totalCountText = phase.totalCountText,
                                    upcomingCountText = phase.upcomingCountText,
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = phase.trains,
                        key = { _, train -> train.index },
                    ) { visibleIndex, train ->
                        MellowEntrance(
                            key = "row_${phase.revealId}_${train.index}",
                            delayMillis = if (visibleIndex < 8) 70 + visibleIndex * 50 else 0,
                            durationMillis = 440,
                            slideOffsetDp = 18.dp,
                            initialScale = 0.98f,
                            modifier = Modifier.animateItem(),
                        ) {
                            ScheduleItemRow(
                                item = train,
                                compact = metrics.isNarrow,
                            )
                        }
                    }

                    if (phase.trains.isNotEmpty()) {
                        item(key = "results_legend") {
                            MellowEntrance(
                                key = "legend_${phase.revealId}",
                                delayMillis = 220,
                                durationMillis = 400,
                                slideOffsetDp = 8.dp,
                                initialScale = 1f,
                            ) {
                                ScheduleLegend(modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                            }
                        }
                    }
                }
            }

            item(key = "footer") {
                Spacer(modifier = Modifier.height(6.dp))
                footerContent()
            }
        }
    }
}

@Composable
private fun TwoPaneScheduleLayout(
    state: ScheduleState,
    metrics: AdaptiveMetrics,
    resultsListState: LazyListState,
    onAction: (ScheduleAction) -> Unit,
    footerContent: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = metrics.maxContentWidth)
                .padding(horizontal = metrics.horizontalPadding, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            HeroHeader(compact = metrics.isShortHeight)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.44f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    PlannerCard(
                        state = state,
                        metrics = metrics,
                        onAction = onAction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    footerContent()
                }

                TwoPaneResultsCard(
                    state = state,
                    metrics = metrics,
                    listState = resultsListState,
                    onAction = onAction,
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun TwoPaneResultsCard(
    state: ScheduleState,
    metrics: AdaptiveMetrics,
    listState: LazyListState,
    onAction: (ScheduleAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Large)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ShirazMetroColors.SurfaceCardTop,
                        ShirazMetroColors.SurfaceCardBottom,
                    ),
                ),
            )
            .border(1.dp, ShirazMetroColors.Border, shape)
            .padding(metrics.cardPadding),
    ) {
        when (val phase = state.resultsPhase) {
            ResultsPhase.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyResultsContent()
                }
            }

            ResultsPhase.Loading -> MellowEntrance(
                key = "two_pane_loading",
                durationMillis = 240,
                slideOffsetDp = 10.dp,
                initialScale = 0.98f,
            ) {
                LoadingResultsContent()
            }
            is ResultsPhase.Error -> ErrorResultsContent(
                startStation = state.startStation,
                destinationStation = state.destinationStation,
                line = state.selectedLine,
                isHoliday = state.isHoliday,
                errorMessage = phase.message.asString(),
                onRetry = { onAction(ScheduleAction.OnCalculateClick) },
            )

            ResultsPhase.NoService -> NoServiceResultsContent(
                startStation = state.startStation,
                destinationStation = state.destinationStation,
                line = state.selectedLine,
                isHoliday = state.isHoliday,
            )

            is ResultsPhase.Loaded -> {
                MellowEntrance(
                    key = "two_pane_summary_${phase.revealId}",
                    durationMillis = 500,
                    slideOffsetDp = 14.dp,
                    initialScale = 0.97f,
                ) {
                    Column {
                        RouteHeader(
                            startStation = phase.startStation,
                            destinationStation = phase.destinationStation,
                            line = phase.line,
                            isHoliday = phase.isHoliday,
                            isFromCache = phase.isFromCache,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        NextTrainSummaryCard(summary = phase.nextTrainSummary)
                        Spacer(modifier = Modifier.height(14.dp))
                        ScheduleListHeader(
                            totalCountText = phase.totalCountText,
                            upcomingCountText = phase.upcomingCountText,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    itemsIndexed(
                        items = phase.trains,
                        key = { _, train -> train.index },
                    ) { visibleIndex, train ->
                        MellowEntrance(
                            key = "two_pane_row_${phase.revealId}_${train.index}",
                            delayMillis = if (visibleIndex < 8) 70 + visibleIndex * 50 else 0,
                            durationMillis = 440,
                            slideOffsetDp = 18.dp,
                            initialScale = 0.98f,
                            modifier = Modifier.animateItem(),
                        ) {
                            ScheduleItemRow(
                                item = train,
                                compact = false,
                            )
                        }
                    }
                }
                if (phase.trains.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ScheduleLegend()
                }
            }
        }
    }
}

@Composable
private fun ObserveResumeLifecycle(
    onResume: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@Preview
@Composable
private fun ScheduleScreenLoadedPreview() {
    ScheduleScreen(
        state = ScheduleState(
            selectedLine = MetroLine.LINE_1,
            availableStations = listOf("نمازی", "زندیه", "احسان"),
            filteredStations = listOf("نمازی", "زندیه", "احسان"),
            lineMetaText = "فاصله حرکت: هر ۱۵ دقیقه  ·  آخرین بروزرسانی: ۱۴۰۵/۰۶/۰۳",
            isStationsLoading = false,
            startStation = "نمازی",
            destinationStation = "احسان",
            resultsPhase = ResultsPhase.Loaded(
                revealId = 1,
                startStation = "نمازی",
                destinationStation = "احسان",
                line = MetroLine.LINE_1,
                isHoliday = false,
                isFromCache = false,
                nextTrainSummary = NextTrainSummaryUi(
                    departureText = "۰۸:۱۵",
                    arrivalText = "۰۸:۳۴",
                    durationText = "۱۹ دقیقه",
                    countdownText = "۴ دقیقه دیگر",
                    isRightNow = false,
                    isArrivingSoon = false,
                ),
                totalCountText = "۴۵",
                upcomingCountText = "۲۸",
                trains = listOf(
                    TrainSlotUi(1, "۰۸:۱۵", "۰۸:۳۴", "۱۹ دقیقه", TrainStatus.NEXT),
                    TrainSlotUi(2, "۰۸:۳۰", "۰۸:۴۹", "۱۹ دقیقه", TrainStatus.UPCOMING),
                ),
            ),
        ),
        onAction = {},
    )
}
