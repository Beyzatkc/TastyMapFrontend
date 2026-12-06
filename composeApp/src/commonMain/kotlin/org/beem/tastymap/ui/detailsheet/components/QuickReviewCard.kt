package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.components.InteractiveCutleryRatingBar
import org.beem.tastymap.ui.components.TastyUserAvatar
import org.beem.tastymap.ui.review.components.TastyPinItem
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.current_user_fallback
import tastymap.composeapp.generated.resources.quick_review_prompt_title
import kotlin.math.roundToInt

@Composable
fun QuickReviewCard(
    userName: String = stringResource(Res.string.current_user_fallback),
    userAvatarUrl: String? = null,
    score: Double,
    onScoreChange: (Double) -> Unit,
    onScoreSelected: (Double) -> Unit,
    titleFontWeight: FontWeight = FontWeight.SemiBold,
    titleFontSize: TextUnit = TextUnit.Unspecified,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    var tempScore by remember(score) { mutableStateOf(score) }

    val resolvedUserName = userName.ifBlank { stringResource(Res.string.current_user_fallback) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ){
        Text(
            text = stringResource(Res.string.quick_review_prompt_title),
            fontFamily = fontFamily,
            fontWeight = titleFontWeight,
            fontSize = titleFontSize,
            color = customColors.textPrimary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TastyUserAvatar(
                name = resolvedUserName,
                imageUrl = userAvatarUrl
            )

            InteractiveCutleryRatingBar(
                score = tempScore,
                onScoreChange = { updated ->
                    tempScore = updated
                    onScoreChange(updated)
                },
                onScoreSelected = { finalScore ->
                    tempScore = finalScore
                    onScoreSelected(finalScore)
                },
                iconSize = 36.dp,
                filledColor = customColors.accentAmber,
                emptyColor = customColors.borderStrong.copy(alpha = 0.35f),
                modifier = Modifier.weight(1f)
            )
        }
    }
}