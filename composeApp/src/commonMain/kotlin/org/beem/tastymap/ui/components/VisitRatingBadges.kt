package org.beem.tastymap.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            NeutralRatingChip(
                label = "TastyMap",
                rating = rating,
                customColors = customColors
            )
        }

        validGoogle?.let { rating ->
            NeutralRatingChip(
                label = "Google",
                rating = rating,
                customColors = customColors
            )
        }
    }
}

@Composable
private fun NeutralRatingChip(
    label: String,
    rating: Double,
    customColors: CustomColors
) {
    Surface(
        color = customColors.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.75.dp, customColors.borderLight.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = customColors.gourmetOrange,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = rating.toString(),
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = customColors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            )
            Text(
                text = "·",
                maxLines = 1,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = customColors.textTertiary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = customColors.textSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                )
            )
        }
    }
}