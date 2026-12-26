package org.beem.tastymap.ui.detailsheet

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.beem.tastymap.core.util.ToastManager
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.place.state.RestaurantDetailIntent
import org.beem.tastymap.ui.map.web.WebDetailScreen
import org.beem.tastymap.ui.review.AddReviewFormContent
import org.koin.compose.viewmodel.koinViewModel

@Composable
actual fun TastyDetailSheet(
    restaurant: Restaurant,
    onDirectionsClick: () -> Unit,
    onDismiss: () -> Unit,
    collapseToPeekTrigger: Int
) {
    val detailScreenModel: RestaurantDetailScreenModel = koinViewModel()
    val pagingState by detailScreenModel.reviewsPagingState.collectAsState()
    val detailsUiState by detailScreenModel.detailsUiState.collectAsState()

    val latestOnDirectionsClick by rememberUpdatedState(onDirectionsClick)
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(restaurant.id) {
        detailScreenModel.loadPlaceData(restaurant.id)
    }

    LaunchedEffect(restaurant.id, detailsUiState.aiSummaryError) {
        detailsUiState.aiSummaryError?.let { errorMsg ->
            ToastManager.show(errorMsg)
        }
    }

    LaunchedEffect(detailScreenModel) {
        detailScreenModel.event.collect { event ->
            when (event) {
                RestaurantDetailEvent.StartDirections -> latestOnDirectionsClick()
                RestaurantDetailEvent.DismissMainSheet -> latestOnDismiss()
                is RestaurantDetailEvent.ShowToast -> ToastManager.show(event.message)
            }
        }
    }
    DisposableEffect(restaurant.id) {
        onDispose {
            detailScreenModel.cancelAiSummaryPolling()
        }
    }
    AnimatedContent(
        targetState = detailsUiState.isAddReviewOpen,
        label = "web_detail_review_transition"
    ) { isReviewOpen ->
        if (isReviewOpen) {
            AddReviewFormContent(
                placeId = restaurant.id,
                restaurantName = restaurant.name,
                initialMainScore = detailsUiState.quickScore,
                existingReview = detailsUiState.details?.userReview,
                showCloseButton = true,
                usePanelOverlay = true,
                onDismiss = {
                    detailScreenModel.handleIntent(RestaurantDetailIntent.DismissAddReview)
                },
                onReviewSubmittedSuccessfully = { review, userSummary ->
                    detailScreenModel.handleIntent(
                        RestaurantDetailIntent.ReviewCreatedLocally(review, userSummary)
                    )
                },
                onReviewUpdatedSuccessfully = { review, userSummary ->
                    detailScreenModel.handleIntent(
                        RestaurantDetailIntent.ReviewUpdatedLocally(review, userSummary)
                    )
                },
                onReviewDeletedSuccessfully = { reviewId, score ->
                    detailScreenModel.handleIntent(
                        RestaurantDetailIntent.ReviewDeletedLocally(reviewId, score)
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            WebDetailScreen(
                restaurant = restaurant,
                detailsUiState = detailsUiState,
                pagingState = pagingState,
                onIntent = detailScreenModel::handleIntent
            )
        }
    }
}