package org.beem.tastymap.ui.map.web

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.paging.TastyPagingState
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.place.model.review.ReviewItem
import org.beem.tastymap.place.state.PlaceDetailsUiState
import org.beem.tastymap.place.state.RestaurantDetailIntent
import org.beem.tastymap.ui.detailsheet.components.TastyDetailTabBar
import org.beem.tastymap.ui.detailsheet.model.DetailTabType
import org.beem.tastymap.ui.detailsheet.model.UserReviewPromptState
import org.beem.tastymap.ui.detailsheet.tabs.OverviewReviewSnippet
import org.beem.tastymap.ui.detailsheet.tabs.hoursTabSection
import org.beem.tastymap.ui.detailsheet.tabs.menuTabSection
import org.beem.tastymap.ui.detailsheet.tabs.overviewTabSection
import org.beem.tastymap.ui.detailsheet.tabs.reviewsTabSection
import org.beem.tastymap.ui.detailsheet.tabs.statsTabSection
import org.beem.tastymap.ui.map.components.RestaurantHeaderDetails
import org.beem.tastymap.ui.map.components.RestaurantStickyTopBar
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_retry
import tastymap.composeapp.generated.resources.user_info_load_failed

@Composable
fun WebDetailScreen(
    restaurant: Restaurant,
    detailsUiState: PlaceDetailsUiState,
    pagingState: TastyPagingState<ReviewItem>,
    onIntent: (RestaurantDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val listState = rememberLazyListState()
    var selectedTab by remember { mutableStateOf(DetailTabType.OVERVIEW) }

    // Başka bir mekana geçildiğinde scroll'u ve sekmeyi sıfırla
    LaunchedEffect(restaurant.id) {
        selectedTab = DetailTabType.OVERVIEW
        listState.scrollToItem(0)
    }

    val featuredReviews = remember(pagingState.items) {
        pagingState.items
            .filter { !it.content.isNullOrBlank() }
            .take(3)
            .map { review ->
                OverviewReviewSnippet(
                    id = review.id.toString(),
                    authorName = review.name,
                    text = review.content.orEmpty(),
                    rating = review.rating
                )
            }
    }

    val reviewPromptState = remember(
        detailsUiState.isLoading,
        detailsUiState.errorMessage,
        detailsUiState.details,
        detailsUiState.nameAndSurname,
        detailsUiState.userProfile,
        detailsUiState.quickScore
    ) {
        UserReviewPromptState(
            isLoading = detailsUiState.isLoading && detailsUiState.details == null,
            hasError = detailsUiState.errorMessage != null && detailsUiState.details == null,
            userOwnReview = detailsUiState.details?.userReview,
            quickReviewUserName = detailsUiState.nameAndSurname,
            quickReviewAvatarUrl = detailsUiState.userProfile,
            quickReviewScore = detailsUiState.quickScore
        )
    }

    val horizontalPadding = 16.dp

    Column(
        modifier = modifier.fillMaxSize()
            .background(customColors.background)
    ) {
        // Sabit Üst Başlık (Kapat & Kaydet)
        RestaurantStickyTopBar(
            title = detailsUiState.details?.name ?: restaurant.name,
            isSaved = false,
            onSaveClick = { },
            onCloseClick = { onIntent(RestaurantDetailIntent.DismissMainSheet) },
            modifier = Modifier
                .fillMaxWidth()
                .background(customColors.background)
                .padding(horizontal = horizontalPadding, vertical = 10.dp)
        )

        // Kaydırılabilir Detay İçeriği
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "web_header_details") {
                RestaurantHeaderDetails(
                    modifier = Modifier
                        .background(customColors.background)
                        .padding(horizontal = horizontalPadding),
                    restaurant = restaurant,
                    detailsUiState = detailsUiState,
                    isOpen = detailsUiState.isOpen,
                    closingTime = detailsUiState.closingTime,
                    isSaved = false,
                    isVisited = detailsUiState.isVisited,
                    isTogglingVisited = detailsUiState.isTogglingVisited,
                    onDirectionsClick = { onIntent(RestaurantDetailIntent.StartDirections) },
                    onVisitedClick = { onIntent(RestaurantDetailIntent.ToggleVisited) }
                )
            }

            if (detailsUiState.isLoading && detailsUiState.details == null) {
                item(key = "web_details_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = customColors.gourmetOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else if (detailsUiState.errorMessage != null && detailsUiState.details == null) {
                item(key = "web_details_error") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.user_info_load_failed),
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            color = customColors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = { onIntent(RestaurantDetailIntent.RetryDetails) },
                            shape = RoundedCornerShape(50),
                            color = customColors.surfaceVariant
                        ) {
                            Text(
                                text = stringResource(Res.string.action_retry),
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = customColors.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            stickyHeader(key = "web_detail_tab_bar") {
                TastyDetailTabBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(customColors.background),
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    selectedColor = customColors.navy
                )
            }

            when (selectedTab) {
                DetailTabType.OVERVIEW -> {
                    overviewTabSection(
                        details = detailsUiState.details,
                        aiSummary = detailsUiState.aiSummaryText,
                        isAiSummaryLoading = detailsUiState.isAiSummaryLoading,
                        aiSummaryError = detailsUiState.aiSummaryError,
                        address = detailsUiState.details?.formattedAddress ?: restaurant.address,
                        category = restaurant.category,
                        phoneNumber = detailsUiState.details?.formattedPhoneNumber,
                        website = detailsUiState.details?.website,
                        featuredReviews = featuredReviews,
                        fontFamily = fontFamily,
                        onSeeAllReviewsClick = { selectedTab = DetailTabType.REVIEWS },
                        reviewPromptState = reviewPromptState,
                        onIntent = onIntent,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }

                DetailTabType.REVIEWS -> {
                    reviewsTabSection(
                        modifier = Modifier.padding(horizontal = horizontalPadding),
                        pagingState = pagingState,
                        fontFamily = fontFamily,
                        onIntent = onIntent,
                        reviewPromptState = reviewPromptState
                    )
                }

                DetailTabType.STATS -> {
                    statsTabSection(
                        modifier = Modifier.padding(horizontal = horizontalPadding),
                        details = detailsUiState.details,
                        fontFamily = fontFamily
                    )
                }

                DetailTabType.HOURS -> {
                    hoursTabSection(
                        details = detailsUiState.details,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }

                DetailTabType.MENU -> {
                    menuTabSection(
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }
            }
        }
    }
}