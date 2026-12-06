package org.beem.tastymap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.beem.tastymap.ui.theme.LocalCustomColors

@Composable
fun TastyDot(
    modifier: Modifier = Modifier,
    size: Dp = 3.dp,
    color: Color = LocalCustomColors.current.textTertiary
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}