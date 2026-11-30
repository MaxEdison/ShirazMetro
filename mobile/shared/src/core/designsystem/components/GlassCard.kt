package com.alirahimi.shirazmetro.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = ShirazMetroRadius.Large,
    borderColor: Color = ShirazMetroColors.Border,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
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
                shape = shape,
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = shape,
            )
            .padding(contentPadding),
        content = content,
    )
}
