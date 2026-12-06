package org.beem.tastymap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.beem.tastymap.ui.review.components.TastyPinItem

@Composable
fun TastyRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    pinSize: Dp = 18.dp,
    pinSpacing: Dp = 4.dp
) {
    val safeRating = rating.coerceIn(0.0, maxRating.toDouble())

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(pinSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until maxRating) {
            val fillFraction = (safeRating - index).coerceIn(0.0, 1.0).toFloat()
            TastyPinItem(
                fillFraction = fillFraction,
                modifier = Modifier.size(pinSize)
            )
        }
    }
}