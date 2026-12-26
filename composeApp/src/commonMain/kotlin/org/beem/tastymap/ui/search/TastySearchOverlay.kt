package org.beem.tastymap.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.search.model.SearchVenue
import org.beem.tastymap.search.state.SearchIntent
import org.beem.tastymap.search.state.SearchUiState
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_clear
import tastymap.composeapp.generated.resources.action_search
import tastymap.composeapp.generated.resources.map_search_placeholder

@Immutable
data class TastySearchOverlayStyle(
    val collapsedCornerRadius: Dp,
    val expandedCornerRadius: Dp,
    val barContainerColor: Color,
    val resultsContainerColor: Color,
    val dividerColor: Color,
    val borderColor: Color,
    val borderWidth: Dp,
    val animationDurationMillis: Int,
    val barHeight: Dp,
    val barHorizontalPadding: Dp,
    val searchIconSize: Dp,
    val loadingIndicatorSize: Dp,
    val clearIconSize: Dp,
    val barIconSpacing: Dp,
    val inputFontSize: TextUnit,
    val resultsMaxHeight: Dp,
    val itemHorizontalPadding: Dp,
    val itemVerticalPadding: Dp,
    val itemBadgeSize: Dp,
    val itemBadgeIconSize: Dp,
    val itemTextSpacing: Dp,
    val itemTitleFontSize: TextUnit,
    val itemSubtitleFontSize: TextUnit,
    val ratingSpacing: Dp,
    val ratingHorizontalPadding: Dp,
    val ratingVerticalPadding: Dp,
    val ratingIconSize: Dp,
    val ratingFontSize: TextUnit,
    val dividerStartPadding: Dp,
    val dividerEndPadding: Dp
)

object TastySearchOverlayDefaults {

    /** Android / Mobil varsayılan stili (mevcut yapı ile birebir aynı) */
    @Composable
    fun defaultStyle(
        barContainerColor: Color = LocalCustomColors.current.surface,
        resultsContainerColor: Color = LocalCustomColors.current.surface,
        borderColor: Color = LocalCustomColors.current.borderLight,
        dividerColor: Color = borderColor
    ): TastySearchOverlayStyle = TastySearchOverlayStyle(
        collapsedCornerRadius = 26.dp,
        expandedCornerRadius = 18.dp,
        barContainerColor = barContainerColor,
        resultsContainerColor = resultsContainerColor,
        dividerColor = dividerColor,
        borderColor = borderColor,
        borderWidth = 0.8.dp,
        animationDurationMillis = 200,
        barHeight = 50.dp,
        barHorizontalPadding = 16.dp,
        searchIconSize = 22.dp,
        loadingIndicatorSize = 18.dp,
        clearIconSize = 18.dp,
        barIconSpacing = 12.dp,
        inputFontSize = 14.sp,
        resultsMaxHeight = 260.dp,
        itemHorizontalPadding = 16.dp,
        itemVerticalPadding = 10.dp,
        itemBadgeSize = 34.dp,
        itemBadgeIconSize = 18.dp,
        itemTextSpacing = 12.dp,
        itemTitleFontSize = 14.sp,
        itemSubtitleFontSize = 12.sp,
        ratingSpacing = 10.dp,
        ratingHorizontalPadding = 7.dp,
        ratingVerticalPadding = 4.dp,
        ratingIconSize = 13.dp,
        ratingFontSize = 12.sp,
        dividerStartPadding = 54.dp,
        dividerEndPadding = 16.dp
    )

    /** Web sol panel için kompakt masaüstü stili */
    @Composable
    fun webStyle(
        barContainerColor: Color = LocalCustomColors.current.surfaceVariant,
        resultsContainerColor: Color = LocalCustomColors.current.surface,
        borderColor: Color = LocalCustomColors.current.borderLight,
        dividerColor: Color = LocalCustomColors.current.borderLight
    ): TastySearchOverlayStyle = TastySearchOverlayStyle(
        collapsedCornerRadius = 14.dp,
        expandedCornerRadius = 16.dp,
        barContainerColor = barContainerColor,
        resultsContainerColor = resultsContainerColor,
        dividerColor = dividerColor,
        borderColor = borderColor,
        borderWidth = 1.dp,
        animationDurationMillis = 180,
        barHeight = 46.dp,
        barHorizontalPadding = 14.dp,
        searchIconSize = 20.dp,
        loadingIndicatorSize = 16.dp,
        clearIconSize = 17.dp,
        barIconSpacing = 10.dp,
        inputFontSize = 13.sp,
        resultsMaxHeight = 360.dp,
        itemHorizontalPadding = 14.dp,
        itemVerticalPadding = 10.dp,
        itemBadgeSize = 32.dp,
        itemBadgeIconSize = 17.dp,
        itemTextSpacing = 10.dp,
        itemTitleFontSize = 13.sp,
        itemSubtitleFontSize = 11.sp,
        ratingSpacing = 8.dp,
        ratingHorizontalPadding = 6.dp,
        ratingVerticalPadding = 3.dp,
        ratingIconSize = 12.dp,
        ratingFontSize = 11.sp,
        dividerStartPadding = 52.dp,
        dividerEndPadding = 14.dp
    )
}

@Composable
fun TastySearchOverlay(
    uiState: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    modifier: Modifier = Modifier,
    style: TastySearchOverlayStyle = TastySearchOverlayDefaults.defaultStyle()
) {
    val customColors = LocalCustomColors.current
    val focusManager = LocalFocusManager.current
    val fontFamily = getAppFontFamily()

    val isExpanded = uiState.isDropdownVisible && uiState.results.isNotEmpty()
    val containerShape = RoundedCornerShape(
        if (isExpanded) style.expandedCornerRadius else style.collapsedCornerRadius
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = style.animationDurationMillis,
                    easing = FastOutSlowInEasing
                )
            ),
        shape = containerShape,
        color = style.barContainerColor,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(style.borderWidth, style.borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(containerShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(style.barHeight)
                    .padding(horizontal = style.barHorizontalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(style.loadingIndicatorSize),
                        strokeWidth = 2.dp,
                        color = customColors.gourmetOrange
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(Res.string.action_search),
                        tint = customColors.gourmetOrange,
                        modifier = Modifier.size(style.searchIconSize)
                    )
                }

                Spacer(modifier = Modifier.width(style.barIconSpacing))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (uiState.query.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.map_search_placeholder),
                            fontFamily = fontFamily,
                            fontSize = style.inputFontSize,
                            fontWeight = FontWeight.Normal,
                            color = customColors.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    BasicTextField(
                        value = uiState.query,
                        onValueChange = { onIntent(SearchIntent.QueryChanged(it)) },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = style.inputFontSize,
                            fontWeight = FontWeight.Medium,
                            color = customColors.textPrimary
                        ),
                        cursorBrush = SolidColor(customColors.gourmetOrange),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                onIntent(SearchIntent.SearchTriggered)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AnimatedVisibility(
                    visible = uiState.query.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = { onIntent(SearchIntent.ClearQuery) },
                        modifier = Modifier
                            .size(28.dp)
                            .pointerHoverIcon(PointerIcon.Hand)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(Res.string.action_clear),
                            tint = customColors.textSecondary,
                            modifier = Modifier.size(style.clearIconSize)
                        )
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = style.dividerColor
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = style.resultsMaxHeight)
                        .background(style.resultsContainerColor)
                ) {
                    itemsIndexed(
                        items = uiState.results,
                        key = { _, venue -> venue.placeId }
                    ) { index, venue ->
                        SearchVenueItem(
                            venue = venue,
                            style = style,
                            onClick = {
                                focusManager.clearFocus()
                                onIntent(SearchIntent.VenueClicked(venue))
                            }
                        )

                        if (index < uiState.results.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(
                                    start = style.dividerStartPadding,
                                    end = style.dividerEndPadding
                                ),
                                thickness = 0.5.dp,
                                color = style.dividerColor.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchVenueItem(
    venue: SearchVenue,
    style: TastySearchOverlayStyle,
    onClick: () -> Unit
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    val isTastyRated = (venue.tastyMapRating ?: 0.0) > 0.0
    val activeRating = if (isTastyRated) venue.tastyMapRating else venue.googleRating
    val hasRating = activeRating != null && activeRating > 0.0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .padding(
                horizontal = style.itemHorizontalPadding,
                vertical = style.itemVerticalPadding
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(style.itemBadgeSize)
                .clip(CircleShape)
                .background(customColors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = customColors.gourmetOrange,
                modifier = Modifier.size(style.itemBadgeIconSize)
            )
        }

        Spacer(modifier = Modifier.width(style.itemTextSpacing))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = venue.name,
                fontFamily = fontFamily,
                fontSize = style.itemTitleFontSize,
                fontWeight = FontWeight.SemiBold,
                color = customColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!venue.vicinity.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = venue.vicinity,
                    fontFamily = fontFamily,
                    fontSize = style.itemSubtitleFontSize,
                    fontWeight = FontWeight.Normal,
                    color = customColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (hasRating) {
            Spacer(modifier = Modifier.width(style.ratingSpacing))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isTastyRated) customColors.accentAmber.copy(alpha = 0.14f) else customColors.surfaceVariant,
                border = BorderStroke(
                    width = 0.5.dp,
                    color = if (isTastyRated) customColors.accentAmber.copy(alpha = 0.35f) else customColors.dividerOnVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = style.ratingHorizontalPadding,
                        vertical = style.ratingVerticalPadding
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (isTastyRated) customColors.accentAmber else customColors.gold,
                        modifier = Modifier.size(style.ratingIconSize)
                    )

                    Spacer(modifier = Modifier.width(3.dp))

                    Text(
                        text = activeRating.toString(),
                        fontFamily = fontFamily,
                        fontSize = style.ratingFontSize,
                        fontWeight = FontWeight.Bold,
                        color = if (isTastyRated) customColors.accentAmber else customColors.textPrimary,
                        lineHeight = style.ratingFontSize
                    )
                }
            }
        }
    }
}