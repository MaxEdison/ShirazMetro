package com.alirahimi.shirazmetro.feature.schedule.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius
import com.alirahimi.shirazmetro.feature.schedule.presentation.StationPickerTarget
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.cd_clear_search
import com.alirahimi.shirazmetro.resources.station_destination_placeholder
import com.alirahimi.shirazmetro.resources.station_no_results
import com.alirahimi.shirazmetro.resources.station_search_placeholder
import com.alirahimi.shirazmetro.resources.station_start_placeholder
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationPickerSheet(
    target: StationPickerTarget,
    stations: List<String>,
    selectedStation: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectStation: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
    )
    val lineColor = MaterialTheme.colorScheme.primary
    val title = when (target) {
        StationPickerTarget.START -> stringResource(Res.string.station_start_placeholder)
        StationPickerTarget.DESTINATION -> stringResource(Res.string.station_destination_placeholder)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ShirazMetroColors.SurfaceSheet,
        contentColor = ShirazMetroColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(ShirazMetroColors.BorderStrong),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ShirazMetroColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            StationSearchField(
                query = searchQuery,
                onQueryChange = onSearchChange,
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (stations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.station_no_results),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShirazMetroColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(
                        items = stations,
                        key = { it },
                    ) { station ->
                        StationOptionRow(
                            name = station,
                            isSelected = station == selectedStation,
                            lineColor = lineColor,
                            onClick = { onSelectStation(station) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StationSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Small)
    val clearDescription = stringResource(Res.string.cd_clear_search)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(ShirazMetroColors.SurfaceTrack)
            .border(1.dp, ShirazMetroColors.BorderStrong, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(Res.string.station_search_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ShirazMetroColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = ShirazMetroColors.TextPrimary,
                ),
                cursorBrush = SolidColor(ShirazMetroColors.Brand),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(ShirazMetroColors.SurfaceElevated)
                    .semantics { contentDescription = clearDescription }
                    .clickable(role = Role.Button, onClick = { onQueryChange("") }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "✕",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShirazMetroColors.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun StationOptionRow(
    name: String,
    isSelected: Boolean,
    lineColor: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val background = if (isSelected) {
        ShirazMetroColors.Brand.copy(alpha = 0.16f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .then(
                    if (isSelected) {
                        Modifier.background(lineColor)
                    } else {
                        Modifier.border(2.dp, lineColor, CircleShape)
                    },
                ),
        )

        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            ),
            color = if (isSelected) ShirazMetroColors.Brand else ShirazMetroColors.TextPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (isSelected) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.titleMedium,
                color = ShirazMetroColors.Brand,
            )
        }
    }
}
