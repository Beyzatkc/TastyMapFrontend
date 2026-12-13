package org.beem.tastymap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.beem.tastymap.ui.theme.CustomColors
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisitRatingBadges(
    tastyMapRating: Double?,
    googleRating: Double?,
    customColors: CustomColors,
    modifier: Modifier = Modifier
) {
    val validTastyMap = tastyMapRating?.takeIf { it > 0.0 }
    val validGoogle = googleRating?.takeIf { it > 0.0 }

    if (validTastyMap == null && validGoogle == null) return

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        validTastyMap?.let { rating ->
            RatingBadgeItem(
                label = "TastyMap",
                rating = rating,
                containerColor = customColors.gourmetOrange.copy(alpha = 0.12f),
                contentColor = customColors.gourmetOrange
            )
        }

        validGoogle?.let { rating ->
            RatingBadgeItem(
                label = "Google",
                rating = rating,
                containerColor = customColors.navy.copy(alpha = 0.10f),
                contentColor = customColors.navy
            )
        }
    }
}

@Composable
private fun RatingBadgeItem(
    label: String,
    rating: Double,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = rating.toString(),
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = contentColor,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = contentColor.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}