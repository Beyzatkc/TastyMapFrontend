package org.beem.tastymap.ui.detailsheet.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.paging.TastyPagingState
import org.beem.tastymap.place.model.review.ReviewItem
import org.beem.tastymap.place.state.RestaurantDetailIntent
import org.beem.tastymap.ui.detailsheet.components.QuickReviewCard
import org.beem.tastymap.ui.detailsheet.components.ReviewItemCard
import org.beem.tastymap.ui.detailsheet.components.UserOwnReviewCard
import org.beem.tastymap.ui.detailsheet.model.UserReviewPromptState
import org.beem.tastymap.ui.theme.LocalCustomColors

fun LazyListScope.reviewsTabSection(
    modifier: Modifier = Modifier,
    pagingState: TastyPagingState<ReviewItem>,
    reviewPromptState: UserReviewPromptState,
    fontFamily: FontFamily,
    onIntent: (RestaurantDetailIntent) -> Unit
) {
    val currentUserName = reviewPromptState.quickReviewUserName.trim()
    val ownReviewId = reviewPromptState.userOwnReview?.reviewId

    val safetyList = pagingState.items
        .distinctBy { it.id }
        .filterNot { review ->
            val matchesOwnId = ownReviewId != null && review.id == ownReviewId
            val matchesOwnName = reviewPromptState.userOwnReview != null &&
                    currentUserName.isNotEmpty() &&
                    review.name.equals(currentUserName, ignoreCase = true)
            matchesOwnId || matchesOwnName
        }
    item {
        val customColors = LocalCustomColors.current
        when {
            reviewPromptState.isLoading -> {
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = customColors.gourmetOrange,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            reviewPromptState.hasError -> {
                Row(
                    modifier = modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kullanıcı bilgisi yüklenemedi",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        color = customColors.textSecondary,
                        fontSize = 13.sp
                    )
                    Surface(
                        onClick = { onIntent(RestaurantDetailIntent.RetryDetails) },
                        shape = RoundedCornerShape(50),
                        color = customColors.surfaceVariant
                    ) {
                        Text(
                            text = "Tekrar Dene",
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = customColors.textPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            reviewPromptState.userOwnReview != null -> {
                val myReview = reviewPromptState.userOwnReview
                UserOwnReviewCard(
                    modifier = Modifier.padding(14.dp),
                    userProfile = reviewPromptState.quickReviewAvatarUrl,
                    review = myReview,
                    onEditClick = { onIntent(RestaurantDetailIntent.OpenAddReview(myReview.rating)) }
                )
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = customColors.borderLight.copy(alpha = 0.65f)
                )
            }
            else -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QuickReviewCard(
                        modifier = Modifier.padding(14.dp),
                        userName = reviewPromptState.quickReviewUserName,
                        userAvatarUrl = reviewPromptState.quickReviewAvatarUrl,
                        score = reviewPromptState.quickReviewScore,
                        onScoreChange = { onIntent(RestaurantDetailIntent.QuickScoreChanged(it)) },
                        onScoreSelected = { finalScore ->
                            onIntent(RestaurantDetailIntent.OpenAddReview(finalScore))
                        }
                    )
                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = customColors.borderLight.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }

    if (safetyList.isEmpty() && !pagingState.isLoading) {
        item {
            val customColors = LocalCustomColors.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz bir değerlendirme bulunmuyor. İlk yorumu sen yap!",
                    fontFamily = fontFamily,
                    color = customColors.textTertiary,
                    fontSize = 14.sp
                )
            }
        }
    } else {
        itemsIndexed(
            items = safetyList,
            key = { index, review ->
                review.id.toString().ifBlank { "fallback_$index" }
            }
        ) { index, review ->
            val customColors = LocalCustomColors.current

            if (index >= safetyList.size - 2 && !pagingState.isLoading && !pagingState.isEndReached) {
                LaunchedEffect(safetyList.size) {
                    onIntent(RestaurantDetailIntent.LoadNextReviews)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ReviewItemCard(review = review)

                if (index < safetyList.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.8.dp,
                        color = customColors.borderLight.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }

    if (pagingState.isLoading) {
        item {
            val customColors = LocalCustomColors.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = customColors.gourmetOrange,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}