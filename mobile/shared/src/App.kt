package com.alirahimi.shirazmetro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroTheme
import com.alirahimi.shirazmetro.core.designsystem.calculateAdaptiveMetrics
import com.alirahimi.shirazmetro.core.designsystem.components.AmbientBackground
import com.alirahimi.shirazmetro.core.designsystem.components.EmptyTrainIllustration
import com.alirahimi.shirazmetro.core.designsystem.components.GlassCard
import com.alirahimi.shirazmetro.core.designsystem.components.HeroHeader
import com.alirahimi.shirazmetro.core.designsystem.components.LineSwitcher
import com.alirahimi.shirazmetro.core.designsystem.components.LineTabItem
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.empty_schedule_subtitle
import com.alirahimi.shirazmetro.resources.empty_schedule_title
import com.alirahimi.shirazmetro.resources.line_1_label
import com.alirahimi.shirazmetro.resources.line_2_label
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.jetbrains.compose.resources.stringResource

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    var selectedLineIndex by remember { mutableIntStateOf(0) }
    val lineAccent = if (selectedLineIndex == 0) ShirazMetroColors.Line1 else ShirazMetroColors.Line2

    ShirazMetroTheme(lineAccentColor = lineAccent) {
        AmbientBackground {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                val metrics = calculateAdaptiveMetrics(maxWidth = maxWidth, maxHeight = maxHeight)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = metrics.horizontalPadding,
                            vertical = if (metrics.isShortHeight) 12.dp else 20.dp,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = metrics.maxContentWidth),
                        verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HeroHeader(compact = metrics.isNarrow || metrics.isShortHeight)

                        val plannerCard: @Composable (Modifier) -> Unit = { cardModifier ->
                            GlassCard(
                                modifier = cardModifier,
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
                                    selectedIndex = selectedLineIndex,
                                    onSelectTab = { selectedLineIndex = it },
                                )
                            }
                        }

                        val resultsCard: @Composable (Modifier) -> Unit = { cardModifier ->
                            GlassCard(
                                modifier = cardModifier,
                                contentPadding = metrics.cardPadding,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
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
                        }

                        if (metrics.isTwoPane) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                plannerCard(Modifier.weight(0.45f))
                                resultsCard(Modifier.weight(0.55f))
                            }
                        } else {
                            plannerCard(Modifier.fillMaxWidth())
                            resultsCard(Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}
