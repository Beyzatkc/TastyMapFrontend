package org.beem.tastymap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TastyCutleryRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    iconSize: Dp = 18.dp,
    iconSpacing: Dp = 4.dp,
    filledColor: Color,
    emptyColor: Color
) {
    PartialVectorRatingBar(
        rating = rating,
        imageVector = Icons.Rounded.Restaurant,
        modifier = modifier,
        maxRating = maxRating,
        iconSize = iconSize,
        iconSpacing = iconSpacing,
        filledColor = filledColor,
        emptyColor = emptyColor
    )
}

@Composable
fun PartialVectorRatingBar(
    rating: Double,
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    iconSize: Dp = 16.dp,
    iconSpacing: Dp = 3.dp,
    filledColor: Color,
    emptyColor: Color
) {
    val safeRating = rating.coerceIn(0.0, maxRating.toDouble())

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(iconSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until maxRating) {
            val fillFraction = (safeRating - index).coerceIn(0.0, 1.0).toFloat()
            PartialVectorIcon(
                imageVector = imageVector,
                fillFraction = fillFraction,
                size = iconSize,
                filledColor = filledColor,
                emptyColor = emptyColor
            )
        }
    }
}

@Composable
fun PartialVectorIcon(
    imageVector: ImageVector,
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
            imageVector = imageVector,
            contentDescription = null,
            tint = emptyColor,
            modifier = Modifier.matchParentSize()
        )

        if (clampedFraction > 0f) {
            Icon(
                imageVector = imageVector,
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