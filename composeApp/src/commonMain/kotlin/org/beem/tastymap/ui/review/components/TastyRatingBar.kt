package org.beem.tastymap.ui.review.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.components.InteractiveCutleryRatingBar
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.rating_desc_below_expectation
import tastymap.composeapp.generated.resources.rating_desc_could_be_better
import tastymap.composeapp.generated.resources.rating_desc_pretty_good
import tastymap.composeapp.generated.resources.rating_desc_prompt
import tastymap.composeapp.generated.resources.rating_desc_unforgettable
import tastymap.composeapp.generated.resources.rating_desc_very_bad
import tastymap.composeapp.generated.resources.rating_desc_very_delicious

@Composable
fun TastyRatingBar(
    rating: Double,
    onRatingChange: (Double) -> Unit,
    onRatingSelected: ((Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    val (description, textColor) = when {
        rating >= 4.5 -> stringResource(Res.string.rating_desc_unforgettable) to customColors.gourmetOrange
        rating >= 4.0 -> stringResource(Res.string.rating_desc_very_delicious) to customColors.accentAmber
        rating >= 3.0 -> stringResource(Res.string.rating_desc_pretty_good) to customColors.textPrimary
        rating >= 2.0 -> stringResource(Res.string.rating_desc_could_be_better) to customColors.textSecondary
        rating >= 1.0 -> stringResource(Res.string.rating_desc_below_expectation) to customColors.error
        rating >= 0.5 -> stringResource(Res.string.rating_desc_very_bad) to customColors.error
        else -> stringResource(Res.string.rating_desc_prompt) to customColors.textTertiary
    }

    var latestScore by remember { mutableDoubleStateOf(rating) }
    LaunchedEffect(rating) {
        latestScore = rating
    }

    val activeColor = if (rating > 0.0) textColor else customColors.accentAmber

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InteractiveCutleryRatingBar(
            score = rating,
            onScoreChange = { updated ->
                latestScore = updated
                onRatingChange(updated)
            },
            onScoreSelected = { finalScore ->
                latestScore = finalScore
                onRatingSelected?.invoke(finalScore.coerceIn(0.5, 5.0).takeIf { latestScore > 0.0 } ?: finalScore)
            },
            iconSize = 36.dp,
            filledColor = activeColor,
            emptyColor = customColors.borderStrong.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth(0.82f)
        )

        Text(
            text = description,
            fontFamily = fontFamily,
            fontSize = 13.sp,
            fontWeight = if (rating > 0.0) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}