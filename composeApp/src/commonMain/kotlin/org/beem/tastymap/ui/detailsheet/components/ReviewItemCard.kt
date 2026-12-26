package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.util.toFormatTimestamp
import org.beem.tastymap.place.model.MapReviewSource
import org.beem.tastymap.place.model.review.ReviewItem
import org.beem.tastymap.review.model.ScoreType
import org.beem.tastymap.ui.components.GoogleRatingBar
import org.beem.tastymap.ui.components.TastyCutleryRatingBar
import org.beem.tastymap.ui.components.TastyRatingBar
import org.beem.tastymap.ui.components.TastyUserAvatar
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReviewItemCard(
    review: ReviewItem,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    var isExpanded by remember { mutableStateOf(false) }
    val isInternal = review.source == MapReviewSource.INTERNAL

    Column(
        modifier = modifier
            .padding(14.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserArea(
                userName = review.name,
                userProfile = review.userProfile,
                isInternal = isInternal,
                createdAt = review.displayTimeMillis.toFormatTimestamp(),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            SourceChipAndRating(
                source = review.source,
                likeCount = review.likeCount
            )
        }

        when (review.source) {
            MapReviewSource.GOOGLE -> {
                GoogleRatingBar(
                    rating = review.rating,
                    starSize = 18.dp,
                    starSpacing = 4.dp,
                    filledColor = customColors.accentAmber,
                    emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
                )
            }
            MapReviewSource.INTERNAL -> {
                TastyCutleryRatingBar(
                    rating = review.rating,
                    iconSize = 18.dp,
                    iconSpacing = 4.dp,
                    filledColor = customColors.accentAmber,
                    emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
                )
            }
            MapReviewSource.UNKNOWN -> {
                TastyCutleryRatingBar(
                    rating = review.rating,
                    iconSize = 18.dp,
                    iconSpacing = 4.dp,
                    filledColor = customColors.accentAmber,
                    emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
                )
            }
        }


        // 2. Yorum Metni
        if (!review.content.isNullOrBlank()) {
            Text(
                text = review.content,
                fontFamily = fontFamily,
                fontSize = 13.sp,
                color = customColors.textBody,
                lineHeight = 19.sp,
                maxLines = if (isExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isExpanded = !isExpanded
                    }
            )
        }

        // 3. Alt Skor Rozetleri
        val subScores = remember(review.scores) {
            review.scores.filter { it.type != ScoreType.OVERALL }
        }
        if (subScores.isNotEmpty()) {
            ReviewRatingChips(
                subScores
            )
        }
    }
}

@Composable
private fun UserArea(
    userName: String,
    userProfile: String? = null,
    isInternal: Boolean,
    createdAt: String,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TastyUserAvatar(
            name = userName,
            imageUrl = userProfile,
            size = 36.dp,
            containerColor = if (isInternal) {
                customColors.gourmetOrange.copy(alpha = 0.14f)
            } else {
                customColors.surfaceVariant
            },
            contentColor = if (isInternal) {
                customColors.gourmetOrange
            } else {
                customColors.textSecondary
            }
        )

        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = userName.ifBlank { "Anonim Gurme" },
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
}

@Composable
private fun SourceChipAndRating(
    source: MapReviewSource,
    likeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val isInternal = source == MapReviewSource.INTERNAL

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (likeCount > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Beğeni Sayısı",
                    tint = customColors.error,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = likeCount.toString(),
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = customColors.textSecondary
                )
            }
        }

        Text(
            text = if (isInternal) "TastyMap" else "Google",
            fontFamily = fontFamily,
            fontSize = 11.sp,
            fontWeight = if (isInternal) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isInternal) customColors.gourmetOrange else customColors.textSecondary
        )
    }
}
