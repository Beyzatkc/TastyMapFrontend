package org.beem.tastymap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.beem.tastymap.ui.theme.LocalCustomColors

@Composable
fun GoogleRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    starSize: Dp = 14.dp,
    starSpacing: Dp = 2.dp,
    filledColor: Color,
    emptyColor: Color
) {
    val safeRating = rating.coerceIn(0.0, maxRating.toDouble())

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(starSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until maxRating) {
            val fillFraction = (safeRating - index).coerceIn(0.0, 1.0).toFloat()
            PartialStarIcon(
                fillFraction = fillFraction,
                size = starSize,
                filledColor = filledColor,
                emptyColor = emptyColor
            )
        }
    }
}

@Composable
private fun PartialStarIcon(
    fillFraction: Float,
    size: Dp,
    filledColor: Color,
    emptyColor: Color,
    modifier: Modifier = Modifier
) {
    val clampedFraction = fillFraction.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .size(size)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = emptyColor,
            modifier = Modifier.matchParentSize()
        )

        if (clampedFraction > 0f) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = filledColor,
                modifier = Modifier
                    .matchParentSize()
                    .drawWithContent {
                        clipRect(
                            left = 0f,
                            top = 0f,
                            right = this.size.width * clampedFraction,
                            bottom = this.size.height
                        ) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )
        }
    }
}

@Preview
@Composable
private fun preview() {
    val customColors = LocalCustomColors.current
    GoogleRatingBar(
        rating = 3.0,
        starSize = 14.dp,
        starSpacing = 2.dp,
        filledColor = customColors.accentAmber,
        emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
    )
}