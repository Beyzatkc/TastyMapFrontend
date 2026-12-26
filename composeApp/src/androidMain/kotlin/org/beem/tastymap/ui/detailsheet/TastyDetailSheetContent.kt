package org.beem.tastymap.ui.detailsheet

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.beem.tastymap.core.paging.TastyPagingState
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.place.model.review.ReviewItem
import org.beem.tastymap.place.state.PlaceDetailsUiState
import org.beem.tastymap.place.state.RestaurantDetailIntent
import org.beem.tastymap.ui.detailsheet.components.PeekHeaderSection
import org.beem.tastymap.ui.detailsheet.components.TastyDetailTabBar
import org.beem.tastymap.ui.detailsheet.model.DetailTabType
import org.beem.tastymap.ui.detailsheet.model.UserReviewPromptState
import org.beem.tastymap.ui.detailsheet.tabs.*
import org.beem.tastymap.ui.map.components.RestaurantHeaderDetails
import org.beem.tastymap.ui.map.components.RestaurantStickyTopBar
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_retry
import tastymap.composeapp.generated.resources.user_info_load_failed
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TastyDetailSheetContent(
    restaurant: Restaurant,
    detailsUiState: PlaceDetailsUiState,
    pagingState: TastyPagingState<ReviewItem>,
    collapseToPeekTrigger: Int,
    onIntent: (RestaurantDetailIntent) -> Unit
) {
    val customColors = LocalCustomColors.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val containerHeightPx = constraints.maxHeight.toFloat()
        val peekHeightPx = with(density) { 124.dp.toPx() }
        val peekOffset = (containerHeightPx - peekHeightPx).coerceAtLeast(0f)
        val halfOffset = containerHeightPx * 0.52f
        val expandedOffset = with(density) { 38.dp.toPx() }

        val offsetY = remember { Animatable(containerHeightPx) }

        val snapAnimationSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )

        LaunchedEffect(restaurant.id, containerHeightPx) {
            offsetY.animateTo(halfOffset, animationSpec = tween(320))
        }

        LaunchedEffect(collapseToPeekTrigger) {
            if (collapseToPeekTrigger > 0 && offsetY.value < peekOffset) {
                offsetY.animateTo(peekOffset, animationSpec = tween(250))
            }
        }

        var dragStartY by remember { mutableStateOf(halfOffset) }

        fun resolveTargetSnap(currentY: Float, startY: Float): Float {
            val delta = currentY - startY
            val threshold = 30f

            return if (delta < -threshold) {
                if (startY > halfOffset + 30f) halfOffset else expandedOffset
            } else if (delta > threshold) {
                if (startY < halfOffset - 30f) halfOffset else peekOffset
            } else {
                val midPoint3to2 = (expandedOffset + halfOffset) / 2f
                val midPoint2to1 = (halfOffset + peekOffset) / 2f
                when {
                    currentY < midPoint3to2 -> expandedOffset
                    currentY < midPoint2to1 -> halfOffset
                    else -> peekOffset
                }
            }
        }

        val isPeekMode = offsetY.value >= (peekOffset - with(density) { 30.dp.toPx() })
        val isExpanded = offsetY.value <= (expandedOffset + with(density) { 6.dp.toPx() })

        val listState = rememberLazyListState()
        val fontFamily = getAppFontFamily()
        var selectedTab by remember { mutableStateOf(DetailTabType.OVERVIEW) }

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

        val nestedScrollConnection = remember(containerHeightPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput && available.y < 0 && offsetY.value > expandedOffset) {
                        val newOffset = (offsetY.value + available.y).coerceAtLeast(expandedOffset)
                        val consumed = offsetY.value - newOffset
                        coroutineScope.launch { offsetY.snapTo(newOffset) }
                        return Offset(0f, -consumed)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    val isListAtTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
                    if (source == NestedScrollSource.UserInput && available.y > 0 && isListAtTop) {
                        val newOffset = (offsetY.value + available.y).coerceAtMost(peekOffset)
                        val consumedY = newOffset - offsetY.value
                        coroutineScope.launch { offsetY.snapTo(newOffset) }
                        return Offset(0f, consumedY)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity = Velocity.Zero

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (offsetY.value > expandedOffset && offsetY.value < peekOffset) {
                        val target = resolveTargetSnap(offsetY.value, expandedOffset)
                        offsetY.animateTo(target, animationSpec = snapAnimationSpec)
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        val sheetDragModifier = Modifier.pointerInput(containerHeightPx) {
            detectVerticalDragGestures(
                onDragStart = { dragStartY = offsetY.value },
                onVerticalDrag = { change, dragAmount ->
                    change.consume()
                    coroutineScope.launch {
                        val target = (offsetY.value + dragAmount).coerceIn(expandedOffset, peekOffset)
                        offsetY.snapTo(target)
                    }
                },
                onDragEnd = {
                    val target = resolveTargetSnap(offsetY.value, dragStartY)
                    coroutineScope.launch {
                        offsetY.animateTo(target, animationSpec = snapAnimationSpec)
                    }
                }
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .offset { IntOffset(0, offsetY.value.roundToInt()) },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = customColors.surface,
            shadowElevation = 6.dp,
            border = BorderStroke(0.8.dp, customColors.borderLight)
        ) {

            Column(modifier = Modifier.fillMaxSize()) {
                // Drag Handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(sheetDragModifier)
                        .padding(top = 8.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .background(
                                color = customColors.borderStrong.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(50)
                            )
                    )
                }

                Crossfade(targetState = isPeekMode, animationSpec = tween(180)) { inPeek ->
                    if (inPeek) {
                        PeekHeaderSection(
                            modifier = sheetDragModifier,
                            restaurant = restaurant,
                            detailsUiState = detailsUiState,
                            isSaved = false,
                            isVisited = detailsUiState.isVisited,
                            isTogglingVisited = detailsUiState.isTogglingVisited,
                            onCloseClick = { onIntent(RestaurantDetailIntent.DismissMainSheet) },
                            onDirectionsClick = { onIntent(RestaurantDetailIntent.StartDirections) },
                            onSaveClick = { },
                            onVisitedClick = { onIntent(RestaurantDetailIntent.ToggleVisited) }
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            RestaurantStickyTopBar(
                                title = detailsUiState.details?.name ?: restaurant.name,
                                isSaved = false,
                                onSaveClick = { },
                                onCloseClick = { onIntent(RestaurantDetailIntent.DismissMainSheet) },
                                modifier = Modifier
                                    .padding(horizontal = 20.dp, vertical = 4.dp)
                                    .then(sheetDragModifier)
                            )
                            LazyColumn(
                                state = listState,
                                userScrollEnabled = isExpanded,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .nestedScroll(nestedScrollConnection)
                                    .then(if (!isExpanded) sheetDragModifier else Modifier),
                                contentPadding = PaddingValues(
                                    top = 6.dp,
                                    bottom = 90.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    RestaurantHeaderDetails(
                                        modifier = Modifier.padding(horizontal = 20.dp),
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

                                item {
                                    when {
                                        detailsUiState.isLoading && detailsUiState.details == null -> {
                                            Box(
                                                modifier = Modifier.fillMaxWidth().height(90.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    color = customColors.gourmetOrange,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }

                                        detailsUiState.errorMessage != null && detailsUiState.details == null -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.user_info_load_failed),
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
                                                        text = stringResource(Res.string.action_retry),
                                                        fontFamily = fontFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp,
                                                        color = customColors.textPrimary,
                                                        modifier = Modifier.padding(
                                                            horizontal = 12.dp,
                                                            vertical = 6.dp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                stickyHeader {
                                    TastyDetailTabBar(
                                        modifier = Modifier.background(customColors.surface),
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
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        )
                                    }

                                    DetailTabType.REVIEWS -> {
                                        reviewsTabSection(
                                            modifier = Modifier.padding(horizontal = 20.dp),
                                            pagingState = pagingState,
                                            fontFamily = fontFamily,
                                            onIntent = onIntent,
                                            reviewPromptState = reviewPromptState
                                        )
                                    }

                                    DetailTabType.STATS -> statsTabSection(
                                        modifier = Modifier.padding(horizontal = 20.dp),
                                        details = detailsUiState.details, fontFamily = fontFamily
                                    )

                                    DetailTabType.HOURS -> hoursTabSection(
                                        details = detailsUiState.details,
                                        fontFamily = fontFamily,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )

                                    DetailTabType.MENU -> menuTabSection(
                                        fontFamily = fontFamily,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}