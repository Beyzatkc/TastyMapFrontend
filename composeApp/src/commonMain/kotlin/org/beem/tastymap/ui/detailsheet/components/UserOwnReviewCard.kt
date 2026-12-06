package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.util.toFormatTimestamp
import org.beem.tastymap.place.model.review.UserReviewSummaryDto
import org.beem.tastymap.ui.components.TastyCutleryRatingBar
import org.beem.tastymap.ui.components.TastyRatingBar
import org.beem.tastymap.ui.components.TastyUserAvatar
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_edit
import tastymap.composeapp.generated.resources.anonymous_user

@Composable
fun UserOwnReviewCard(
    userProfile: String? = null,
    review: UserReviewSummaryDto,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val createdAt = review.createdAt.toFormatTimestamp()
    val displayUserName = review.userName.ifBlank { stringResource(Res.string.anonymous_user) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TastyUserAvatar(
                    name = review.userName,
                    imageUrl = userProfile
                )
                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = displayUserName,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 16.sp,
                        color = customColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = createdAt,
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        color = customColors.textTertiary,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = onEditClick,
                shape = CircleShape,
                color = customColors.surface,
                modifier = Modifier
                    .size(32.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(Res.string.action_edit),
                        tint = customColors.textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

        }

        TastyCutleryRatingBar(
            rating = review.rating,
            iconSize = 18.dp,
            iconSpacing = 4.dp,
            filledColor = customColors.accentAmber,
            emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
        )

        review.text?.takeIf { it.isNotBlank() }?.let { reviewText ->
            Text(
                text = reviewText,
                fontFamily = fontFamily,
                fontSize = 13.sp,
                color = customColors.textBody,
                lineHeight = 19.sp,
                maxLines = 4
            )
        }
        ReviewRatingChips(
            subScores = review.scores
        )
    }
}