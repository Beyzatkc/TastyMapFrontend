package org.beem.tastymap.ui.profile.myprofile.visit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import org.beem.tastymap.core.util.formatToRelativeDateTime
import org.beem.tastymap.data.model.visit.VisitResponse
import org.beem.tastymap.ui.components.DialogConfig
import org.beem.tastymap.ui.components.TastyConfirmDialog
import org.beem.tastymap.ui.components.TastyPullToRefreshBox
import org.beem.tastymap.ui.components.responsiveContentWidth
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.active_devices_retry
import tastymap.composeapp.generated.resources.dialog_delete_visit_message
import tastymap.composeapp.generated.resources.profile_back_cd
import tastymap.composeapp.generated.resources.visit_history_empty
import tastymap.composeapp.generated.resources.visit_history_title
import tastymap.composeapp.generated.resources.visit_item_category_unspecified
import tastymap.composeapp.generated.resources.visit_item_delete_desc
import tastymap.composeapp.generated.resources.visit_item_rating_desc

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import org.beem.tastymap.core.util.ToastManager
import org.beem.tastymap.ui.components.VisitRatingBadges
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitScreen(navController: NavController) {
    val screenModel = koinViewModel<VisitViewModel>()
    val uiState by screenModel.state.collectAsState()
    val customColors = LocalCustomColors.current

    var activeDialog by remember { mutableStateOf<DialogConfig?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            ToastManager.show(message)
        }
    }

    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            uiState.isInitialLoadCompleted &&
                    !uiState.isLoading &&
                    !uiState.isLoadingMore &&
                    !uiState.isLastPage &&
                    uiState.errorMessage == null &&
                    totalItems > 0 &&
                    lastVisibleItem >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            screenModel.loadMore()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.profile_back_cd),
                            tint = customColors.textPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(Res.string.visit_history_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = customColors.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = customColors.background,
                    scrolledContainerColor = customColors.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(customColors.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TastyPullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { screenModel.syncWithServer(isPullToRefresh = true) },
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val isError = !uiState.errorMessage.isNullOrBlank()
                    val isEmpty = uiState.items.isEmpty()

                    when {
                        uiState.isLoading && isEmpty && !isError -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = customColors.gourmetOrange)
                            }
                        }

                        isError && isEmpty -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                FilledTonalButton(
                                    onClick = { screenModel.syncWithServer(isPullToRefresh = false) },
                                    enabled = !uiState.isLoading,
                                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = customColors.surfaceVariant,
                                        contentColor = customColors.textPrimary
                                    )
                                ) {
                                    AnimatedContent(
                                        targetState = uiState.isLoading,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "ButtonLoadingTransition"
                                    ) { loading ->
                                        if (loading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = customColors.textPrimary
                                            )
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = stringResource(Res.string.active_devices_retry),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = stringResource(Res.string.active_devices_retry),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        isEmpty -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Place,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = customColors.placeHolderIcon.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(Res.string.visit_history_empty),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = customColors.textSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }

                        else -> {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .responsiveContentWidth()
                                    .fillMaxHeight(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.items,
                                    key = { it.visitId }
                                ) { visit ->
                                    val deleteTitle = stringResource(Res.string.visit_item_delete_desc)
                                    val deleteMessage = stringResource(Res.string.dialog_delete_visit_message, visit.placeName ?: "")
                                    VisitItemCard(
                                        visit = visit,
                                        onItemClick = {
                                            // YENİ: İleride mekân detay ekranına geçiş için navController kullanılabilir:
                                            // navController.navigate(PlaceDetailRoute(placeId = visit.placeId))
                                        },
                                        onDeleteClick = {
                                            activeDialog = DialogConfig(
                                                title = deleteTitle,
                                                message = deleteMessage,
                                                confirmText = "Sil",
                                                isDestructive = true,
                                                onConfirm = { screenModel.deleteVisit(visit.visitId) }
                                            )
                                        }
                                    )
                                }

                                if (!uiState.isLastPage) {
                                    if (uiState.isLoadingMore) {
                                        item {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(24.dp),
                                                    color = customColors.gourmetOrange,
                                                    strokeWidth = 2.5.dp
                                                )
                                            }
                                        }
                                    } else if (uiState.isLoadingMoreError) {
                                        item {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                IconButton(
                                                    onClick = {
                                                        screenModel.clearMessages()
                                                        screenModel.loadMore()
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Refresh,
                                                        contentDescription = stringResource(Res.string.active_devices_retry),
                                                        tint = customColors.textSecondary,
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                }
                                                Text(
                                                    text = stringResource(Res.string.active_devices_retry),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = customColors.textSecondary,
                                                        fontWeight = FontWeight.Medium
                                                    )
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
        }

        activeDialog?.let { config ->
            TastyConfirmDialog(
                config = config,
                onDismiss = { activeDialog = null }
            )
        }
    }
}
@Composable
private fun VisitItemCard(
    visit: VisitResponse,
    onItemClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val customColors = LocalCustomColors.current
    var isExpanded by remember { mutableStateOf(false) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "ChevronRotation"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isExpanded) {
            customColors.borderStrong.copy(alpha = 0.9f)
        } else {
            customColors.borderLight.copy(alpha = 0.85f)
        },
        label = "CardBorderColor"
    )

    val locationText = visit.formattedAddress?.takeIf { it.isNotBlank() }
        ?: listOfNotNull(
            visit.neighbourhood?.takeIf { it.isNotBlank() },
            visit.district?.takeIf { it.isNotBlank() },
            visit.city?.takeIf { it.isNotBlank() }
        ).joinToString(", ")

    val formattedCategories = remember(visit.categories) {
        visit.categories
            ?.split(",")
            ?.map { it.trim().replace("_", " ") }
            ?.filter { it.isNotBlank() }
            ?.joinToString(" • ") { word ->
                word.replaceFirstChar { it.uppercase() }
            }
            ?.takeIf { it.isNotBlank() }
    }

    val buttonContentColor = if (customColors.isDark) customColors.navyDark else Color.White

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { isExpanded = !isExpanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        shape = RoundedCornerShape(20.dp),
        color = customColors.surface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (isExpanded) 2.dp else 0.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 1. Üst Başlık Satırı
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(13.dp),
                    color = customColors.surfaceVariant,
                    border = BorderStroke(0.75.dp, customColors.borderLight.copy(alpha = 0.8f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = null,
                            tint = customColors.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = visit.placeName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            color = customColors.textPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = formattedCategories
                            ?: stringResource(Res.string.visit_item_category_unspecified),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = customColors.textSecondary,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = customColors.surfaceVariant.copy(alpha = 0.8f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = customColors.textSecondary,
                            modifier = Modifier
                                .size(19.dp)
                                .graphicsLayer { rotationZ = chevronRotation }
                        )
                    }
                }
            }

            // 2. Nötr Gri Puan Rozetleri
            val hasAnyRating =
                (visit.tastyMapRating ?: 0.0) > 0.0 || (visit.googleRating ?: 0.0) > 0.0
            if (hasAnyRating) {
                VisitRatingBadges(
                    tastyMapRating = visit.tastyMapRating,
                    googleRating = visit.googleRating,
                    customColors = customColors,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            // 3. Açılır Detay Paneli ve Aksiyonlar
            if (isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = customColors.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(0.75.dp, customColors.borderLight.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        if (locationText.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Outlined.Place,
                                    contentDescription = null,
                                    tint = customColors.textSecondary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = locationText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = customColors.textBody,
                                        lineHeight = 18.sp
                                    ),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (locationText.isNotEmpty()) {
                            HorizontalDivider(
                                color = customColors.borderLight.copy(alpha = 0.7f),
                                thickness = 0.75.dp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = customColors.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatToRelativeDateTime(visit.createdAt),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = customColors.textSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDeleteClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = customColors.textSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(Res.string.visit_item_delete_desc),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Sil",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Button(
                        onClick = onItemClick,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = customColors.navy,
                            contentColor = buttonContentColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "Mekana Git",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.1.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}