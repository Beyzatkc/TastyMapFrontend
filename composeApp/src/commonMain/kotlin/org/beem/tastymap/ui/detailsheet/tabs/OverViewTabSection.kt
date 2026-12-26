package org.beem.tastymap.ui.detailsheet.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.beem.tastymap.core.util.PlaceOpenStatus
import org.beem.tastymap.core.util.WeekdayKey
import org.beem.tastymap.core.util.calculateTodayStatus
import org.beem.tastymap.core.util.formatOneDecimal
import org.beem.tastymap.core.util.getCurrentTurkishDay
import org.beem.tastymap.core.util.toPlainTextClipEntry
import org.beem.tastymap.place.model.details.PlaceDetailsResult
import org.beem.tastymap.place.state.RestaurantDetailIntent
import org.beem.tastymap.ui.components.TastyDot
import org.beem.tastymap.ui.detailsheet.components.QuickReviewCard
import org.beem.tastymap.ui.detailsheet.components.TastyAiSummaryCard
import org.beem.tastymap.ui.detailsheet.components.UserOwnReviewCard
import org.beem.tastymap.ui.detailsheet.model.AboutRowItem
import org.beem.tastymap.ui.detailsheet.model.UserReviewPromptState
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.about_label_address
import tastymap.composeapp.generated.resources.about_label_category
import tastymap.composeapp.generated.resources.about_label_phone
import tastymap.composeapp.generated.resources.about_label_website
import tastymap.composeapp.generated.resources.about_title
import tastymap.composeapp.generated.resources.action_collapse
import tastymap.composeapp.generated.resources.action_expand
import tastymap.composeapp.generated.resources.action_retry
import tastymap.composeapp.generated.resources.action_see_all
import tastymap.composeapp.generated.resources.ai_summary_load_failed
import tastymap.composeapp.generated.resources.ai_summary_preparing
import tastymap.composeapp.generated.resources.closing_time_format
import tastymap.composeapp.generated.resources.featured_reviews_title
import tastymap.composeapp.generated.resources.hours_closed_all_day
import tastymap.composeapp.generated.resources.hours_hide_weekly
import tastymap.composeapp.generated.resources.hours_open_24
import tastymap.composeapp.generated.resources.hours_show_all
import tastymap.composeapp.generated.resources.opening_hours_title
import tastymap.composeapp.generated.resources.opening_time_format
import tastymap.composeapp.generated.resources.status_closed
import tastymap.composeapp.generated.resources.status_hours_info
import tastymap.composeapp.generated.resources.status_hours_unspecified
import tastymap.composeapp.generated.resources.status_open
import tastymap.composeapp.generated.resources.user_info_load_failed
import tastymap.composeapp.generated.resources.your_review_title
import kotlin.String
import kotlin.time.Duration.Companion.milliseconds

data class OverviewReviewSnippet(
    val id: String,
    val authorName: String,
    val text: String,
    val rating: Double
)
@Composable
fun AiSummaryLoadingCard(
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "ai_loading")

    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val iconAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_pulse"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            customColors.gourmetOrange.copy(alpha = 0.08f),
            customColors.gourmetOrange.copy(alpha = 0.24f),
            customColors.gourmetOrange.copy(alpha = 0.08f)
        ),
        start = Offset(shimmerTranslate, 0f),
        end = Offset(shimmerTranslate + 260f, 120f)
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = customColors.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = customColors.gourmetOrange.copy(alpha = iconAlpha),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(Res.string.ai_summary_preparing),
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = customColors.textPrimary.copy(alpha = 0.85f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
            }
        }
    }
}
fun LazyListScope.overviewTabSection(
    details: PlaceDetailsResult?,
    aiSummary: String? = null,
    aiSummaryError: String? = null,
    isAiSummaryLoading: Boolean = false,
    address: String?,
    category: String?,
    phoneNumber: String? = null,
    website: String? = null,
    featuredReviews: List<OverviewReviewSnippet> = emptyList(),
    reviewPromptState: UserReviewPromptState,
    onIntent: (RestaurantDetailIntent) -> Unit,
    fontFamily: FontFamily,
    onSeeAllReviewsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (isAiSummaryLoading) {
        item(key = "ai_summary_loading") {
            AiSummaryLoadingCard(
                fontFamily = fontFamily,
                modifier = modifier
            )
        }
    }else if (aiSummaryError != null) {
        item(key = "ai_summary_error") {
            val customColors = LocalCustomColors.current
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = customColors.surfaceVariant,
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = aiSummaryError,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        color = customColors.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { onIntent(RestaurantDetailIntent.RetryAiSummary) },
                        shape = RoundedCornerShape(50),
                        color = customColors.surface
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
    } else if (!aiSummary.isNullOrBlank()) {
        item(key = "ai_summary") {
            AiSummary(
                summary = aiSummary,
                modifier = modifier
            )
        }
    }

    item(key = "overview_hours") {
        ExpandableOpeningHoursCard(
            weekdayText = details?.openingHours?.weekdayText.orEmpty(),
            fontFamily = fontFamily,
            modifier = modifier
        )
    }

    // 2. Öne Çıkan Yorumlar (Renkli Kartlar)
    if (featuredReviews.isNotEmpty()) {
        item(key = "overview_featured_reviews") {
            FeaturedReviewsSection(
                reviews = featuredReviews,
                fontFamily = fontFamily,
                onSeeAllClick = onSeeAllReviewsClick,
                modifier = modifier
            )
        }
    }

    item(key = "user_review_area") {
        UserReviewArea(
            reviewPromptState = reviewPromptState,
            onIntent = onIntent,
            modifier = modifier
        )
    }

    // 3. Hakkında & Adres
    item(key = "overview_about") {
        AboutPlaceSection(
            address = address,
            category = category,
            phoneNumber = phoneNumber,
            website = website,
            fontFamily = fontFamily,
            modifier = modifier
        )
    }
}

@Composable
private fun ExpandableOpeningHoursCard(
    weekdayText: List<String>,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f)

    val hasHours = weekdayText.isNotEmpty()
    val (currentStatus, todayHoursText) = remember(weekdayText) {
        if (hasHours) weekdayText.calculateTodayStatus() else PlaceOpenStatus.UNKNOWN to null
    }

    val todayTurkishName = remember { getCurrentTurkishDay() }
    val currentDayKey = remember(todayTurkishName) {
        WeekdayKey.fromRawDay(todayTurkishName)
    }

    val open24Label = stringResource(Res.string.hours_open_24)
    val closedAllDayLabel = stringResource(Res.string.hours_closed_all_day)

    val localizedTodayHours = remember(todayHoursText, open24Label, closedAllDayLabel) {
        todayHoursText?.let { localizeHoursValue(it, open24Label, closedAllDayLabel) }
    }

    val title = stringResource(Res.string.opening_hours_title)

    val statusColor = when (currentStatus) {
        PlaceOpenStatus.OPEN -> customColors.accentEmerald
        PlaceOpenStatus.CLOSED -> customColors.error
        PlaceOpenStatus.UNKNOWN -> customColors.textSecondary
    }

    val statusLabel = when (currentStatus) {
        PlaceOpenStatus.OPEN -> stringResource(Res.string.status_open)
        PlaceOpenStatus.CLOSED -> stringResource(Res.string.status_closed)
        PlaceOpenStatus.UNKNOWN -> stringResource(
            if (hasHours) Res.string.status_hours_info else Res.string.status_hours_unspecified
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = customColors.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = hasHours) { expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = customColors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = title,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = customColors.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.padding(start = 25.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = statusColor
                        )
                        if (localizedTodayHours != null) {
                            val parts = localizedTodayHours.split('-', '–', '—').map { it.trim() }
                            val openingTime = parts.getOrNull(0)
                            val closingTime = parts.getOrNull(1)

                            val secondaryText = when {
                                currentStatus == PlaceOpenStatus.OPEN && !closingTime.isNullOrBlank() -> {
                                    stringResource(Res.string.closing_time_format, closingTime)
                                }
                                currentStatus == PlaceOpenStatus.CLOSED && !openingTime.isNullOrBlank() -> {
                                    stringResource(Res.string.opening_time_format, openingTime)
                                }
                                else -> localizedTodayHours
                            }

                            TastyDot(color = customColors.textPrimary)
                            Text(
                                text = secondaryText,
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                color = customColors.textBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (hasHours) {
                        Text(
                            modifier = Modifier.padding(start = 25.dp),
                            text = stringResource(
                                if (expanded) Res.string.hours_hide_weekly else Res.string.hours_show_all
                            ),
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            color = customColors.textSecondary
                        )
                    }
                }

                if (hasHours) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(
                            if (expanded) Res.string.action_collapse else Res.string.action_expand
                        ),
                        tint = customColors.textBody,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded && hasHours,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(
                        color = customColors.borderLight,
                        thickness = 1.dp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    weekdayText.forEach { itemText ->
                        val parts = itemText.split(":", limit = 2)
                        val rawDay = parts.getOrNull(0)?.trim().orEmpty()
                        val rawHours = parts.getOrNull(1)?.trim().orEmpty()

                        val weekdayKey = WeekdayKey.fromRawDay(rawDay)
                        val localizedDay = weekdayKey?.let { stringResource(it.stringRes) } ?: rawDay
                        val localizedHours = localizeHoursValue(rawHours, open24Label, closedAllDayLabel)

                        val isToday = if (weekdayKey != null && currentDayKey != null) {
                            weekdayKey == currentDayKey
                        } else {
                            rawDay.equals(todayTurkishName, ignoreCase = true)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isToday) customColors.navy.copy(alpha = 0.10f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = if (isToday) 10.dp else 4.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isToday) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(customColors.navy)
                                    )
                                }
                                Text(
                                    text = localizedDay,
                                    fontFamily = fontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) customColors.navy else customColors.textPrimary
                                )
                            }

                            Text(
                                text = localizedHours,
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isToday) customColors.navy else customColors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiSummary(
    summary: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
    ) {
        TastyAiSummaryCard(
            summary = summary
        )
    }
}

@Composable
private fun FeaturedReviewsSection(
    reviews: List<OverviewReviewSnippet>,
    fontFamily: FontFamily,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isHovered by remember { mutableStateOf(false) }
    val canScrollBackward by remember { derivedStateOf { listState.canScrollBackward } }
    val canScrollForward by remember { derivedStateOf { listState.canScrollForward } }

    // 230.dp kart genişliği + 10.dp kart arası boşluk
    val scrollStepPx = remember(density) { with(density) { 240.dp.toPx() } }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.featured_reviews_title),
                fontFamily = fontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = customColors.textPrimary
            )
            Text(
                text = stringResource(Res.string.action_see_all),
                fontFamily = fontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = customColors.navy,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onSeeAllClick() }
                    .pointerHoverIcon(PointerIcon.Hand)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                PointerEventType.Enter -> isHovered = true
                                PointerEventType.Exit -> isHovered = false
                            }
                        }
                    }
                }
        ) {
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(reviews, key = { _, item -> item.id }) { _, review ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = customColors.surfaceVariant,
                        modifier = Modifier
                            .width(230.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSeeAllClick() }
                            .pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatQuote,
                                    contentDescription = null,
                                    tint = customColors.textBody,
                                    modifier = Modifier.size(18.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = customColors.accentAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = review.rating.formatOneDecimal(','),
                                        fontFamily = fontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = customColors.textPrimary
                                    )
                                }
                            }

                            Text(
                                text = review.text,
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = customColors.textPrimary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = "— ${review.authorName}",
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = customColors.textBody,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Sol Ok
            this@Column.AnimatedVisibility(
                visible = isHovered && canScrollBackward,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            ) {
                CarouselArrowButton(
                    icon = Icons.Rounded.ChevronLeft,
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollBy(-scrollStepPx)
                        }
                    }
                )
            }

            // Sağ Ok
            this@Column.AnimatedVisibility(
                visible = isHovered && canScrollForward,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            ) {
                CarouselArrowButton(
                    icon = Icons.Rounded.ChevronRight,
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollBy(scrollStepPx)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CarouselArrowButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = customColors.surface.copy(alpha = 0.94f),
        border = BorderStroke(0.8.dp, customColors.borderLight),
        shadowElevation = 3.dp,
        modifier = modifier
            .size(30.dp)
            .pointerHoverIcon(PointerIcon.Hand)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = customColors.textPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AboutPlaceSection(
    address: String?,
    category: String?,
    phoneNumber: String?,
    website: String?,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val addressLabel = stringResource(Res.string.about_label_address)
    val categoryLabel = stringResource(Res.string.about_label_category)
    val phoneLabel = stringResource(Res.string.about_label_phone)
    val websiteLabel = stringResource(Res.string.about_label_website)

    val rows = remember(address, category, phoneNumber, website, addressLabel, categoryLabel, phoneLabel, websiteLabel) {
        buildList {
            if (!address.isNullOrBlank()) {
                add(AboutRowItem(Icons.Rounded.LocationOn, addressLabel, address, copyable = true))
            }
            if (!category.isNullOrBlank()) {
                add(AboutRowItem(Icons.Rounded.Restaurant, categoryLabel, category, copyable = false))
            }
            if (!phoneNumber.isNullOrBlank()) {
                add(AboutRowItem(Icons.Rounded.Phone, phoneLabel, phoneNumber, copyable = true))
            }
            if (!website.isNullOrBlank()) {
                add(AboutRowItem(Icons.Rounded.Language, websiteLabel, website, copyable = true))
            }
        }
    }

    if (rows.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(Res.string.about_title),
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = customColors.textPrimary
        )

        Column(
            modifier = Modifier.padding(horizontal = 0.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            rows.forEachIndexed { index, item ->
                AboutInfoRow(
                    index = index,
                    lastIndex = rows.lastIndex,
                    icon = item.icon,
                    label = item.label,
                    value = item.value,
                    fontFamily = fontFamily,
                    copyable = item.copyable
                )
            }
        }
    }
}

@Composable
private fun AboutInfoRow(
    index: Int,
    lastIndex: Int,
    icon: ImageVector,
    label: String,
    value: String,
    fontFamily: FontFamily,
    copyable: Boolean = false,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copied by remember(value) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500.milliseconds)
            copied = false
        }
    }

    val topRadius = if (index == 0) 12.dp else 4.dp
    val bottomRadius = if (index == lastIndex) 12.dp else 4.dp
    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )

    Surface(
        modifier = modifier,
        color = customColors.surfaceVariant,
        shape = shape
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = customColors.textSecondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    fontFamily = fontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = customColors.textTertiary
                )
                SelectionContainer {
                    Text(
                        text = value,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = customColors.textPrimary
                    )
                }
            }

            if (copyable) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            scope.launch {
                                clipboard.setClipEntry(value.toPlainTextClipEntry())
                                copied = true
                            }
                        }
                        .pointerHoverIcon(PointerIcon.Hand),
                    contentAlignment = Alignment.Center
                ) {
                    Crossfade(targetState = copied, label = "CopyIconFade") { isCopied ->
                        Icon(
                            imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = if (isCopied) customColors.accentEmerald else customColors.textTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserReviewArea(
    reviewPromptState: UserReviewPromptState,
    onIntent: (RestaurantDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontFamily = getAppFontFamily()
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
        reviewPromptState.userOwnReview != null -> {
            val myReview = reviewPromptState.userOwnReview
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.your_review_title),
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = customColors.textPrimary
                )
                UserOwnReviewCard(
                    userProfile = reviewPromptState.quickReviewAvatarUrl,
                    review = myReview,
                    onEditClick = { onIntent(RestaurantDetailIntent.OpenAddReview(myReview.rating)) }
                )
            }
        }
        else -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                QuickReviewCard(
                    modifier = modifier,
                    userName = reviewPromptState.quickReviewUserName,
                    userAvatarUrl = reviewPromptState.quickReviewAvatarUrl,
                    score = reviewPromptState.quickReviewScore,
                    onScoreChange = { onIntent(RestaurantDetailIntent.QuickScoreChanged(it)) },
                    onScoreSelected = { finalScore ->
                        onIntent(RestaurantDetailIntent.OpenAddReview(finalScore))
                    },
                    titleFontSize = 15.sp,
                    titleFontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(name = "ASd")
@Composable
private fun AboutPlaceSectionPreview() {
    AboutPlaceSection(
        address = "Bosna Hersek Mah. Osmanlı Cad. No:42, Selçuklu / Konya",
        category = "Burger & Ev Yapımı Soslar",
        phoneNumber = "+90 (332) 241 42 42",
        website = "www.tastymap.app",
        fontFamily = getAppFontFamily(),
        modifier = Modifier.padding(16.dp)
    )
}

private fun localizeHoursValue(
    rawHours: String,
    open24Label: String,
    closedAllDayLabel: String
): String {
    val lower = rawHours.trim().lowercase()
    return when {
        lower.contains("24 saat açık") || lower.contains("open 24 hours") -> open24Label
        lower.contains("tüm gün kapalı") || lower.contains("kapalı") || lower.contains("closed") -> closedAllDayLabel
        else -> rawHours
    }
}