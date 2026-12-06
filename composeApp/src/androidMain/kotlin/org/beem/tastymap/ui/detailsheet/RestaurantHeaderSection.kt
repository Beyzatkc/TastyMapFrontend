package org.beem.tastymap.ui.detailsheet

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.util.formatInteger
import org.beem.tastymap.core.util.formatOneDecimal
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.place.state.PlaceDetailsUiState
import org.beem.tastymap.ui.components.GoogleRatingBar
import org.beem.tastymap.ui.components.TastyCutleryRatingBar
import org.beem.tastymap.ui.components.TastyDot
import org.beem.tastymap.ui.components.TastyRatingBar
import org.beem.tastymap.ui.detailsheet.components.TastyAiSummaryCard
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_close
import tastymap.composeapp.generated.resources.action_directions
import tastymap.composeapp.generated.resources.action_save
import tastymap.composeapp.generated.resources.action_saved
import tastymap.composeapp.generated.resources.closing_time_format
import tastymap.composeapp.generated.resources.status_closed
import tastymap.composeapp.generated.resources.status_open

@Composable
fun RestaurantHeaderDetails(
    modifier: Modifier = Modifier,
    restaurant: Restaurant,
    detailsUiState: PlaceDetailsUiState,
    isOpen: Boolean = false,
    closingTime: String? = null,
    isSaved: Boolean = false,
    onDirectionsClick: () -> Unit = {}
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val details = detailsUiState.details

    val tastyRating = details?.tastyMapRating ?: 0.0
    val tastyReviewCount = details?.tastyMapReviewCount ?: 0
    val googleRating = details?.googleRating ?: 0.0
    val googleReviewCount = details?.googleReviewCount ?: 0

    val primaryCategory = details?.types?.firstOrNull { it != "point_of_interest" && it != "establishment" }
        ?.replace("_", " ")
        ?.replaceFirstChar { it.uppercase() }
        ?: restaurant.category.replaceFirstChar { it.uppercase() }

    val saveIconColor by animateColorAsState(
        if (isSaved) customColors.gourmetOrange else customColors.textBody
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(-1.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tastyRating.formatOneDecimal(','),
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = customColors.textPrimary
                )
                TastyCutleryRatingBar(
                    rating = tastyRating,
                    iconSize = 18.dp,
                    iconSpacing = 4.dp,
                    filledColor = customColors.accentAmber,
                    emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
                )
                Text(
                    text = "(${tastyReviewCount.formatInteger()})",
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    color = customColors.textBody
                )
                TastyDot(color = customColors.textBody)
                Text(
                    text = "TastyMap",
                    fontFamily = fontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = customColors.textSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = googleRating.formatOneDecimal(','),
                    fontFamily = fontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = customColors.textPrimary
                )
                GoogleRatingBar(
                    rating = googleRating,
                    starSize = 18.dp,
                    starSpacing = 4.dp,
                    filledColor = customColors.accentAmber,
                    emptyColor = customColors.borderStrong.copy(alpha = 0.5f)
                )
                Text(
                    text = "(${googleReviewCount.formatInteger()})",
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    color = customColors.textBody
                )
                TastyDot(color = customColors.textBody)
                Text(
                    text = "Google",
                    fontFamily = fontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = customColors.textSecondary
                )
            }

            // 3. Kategori
            if (primaryCategory.isNotBlank()) {
                Text(
                    text = primaryCategory,
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    color = customColors.textBody,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 4. Açık / Kapalı + Kapanış Saati
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(if (isOpen) Res.string.status_open else Res.string.status_closed),
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOpen) customColors.accentEmerald else customColors.error
                )

                closingTime?.takeIf { it.isNotBlank() }?.let { closeTime ->
                    TastyDot(color = customColors.textBody)
                    Text(
                        text = stringResource(Res.string.closing_time_format, closeTime),
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        color = customColors.textBody
                    )
                }
            }
        }

        val directionsLabel = stringResource(Res.string.action_directions)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onDirectionsClick,
                shape = CircleShape,
                color = customColors.gourmetOrange,
                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = directionsLabel,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = directionsLabel,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun RestaurantStickyTopBar(
    title: String,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    onSaveClick: () -> Unit = {},
    onCloseClick: () -> Unit = {}
) {
    val fontFamily = getAppFontFamily()
    val customColors = LocalCustomColors.current

    val saveIconColor by animateColorAsState(
        targetValue = if (isSaved) customColors.gourmetOrange else customColors.textBody
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontFamily = fontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                color = customColors.textPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            IconButton(
                onClick = onSaveClick,
                modifier = Modifier
                    .size(36.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(if (isSaved) Res.string.action_saved else Res.string.action_save),
                    tint = saveIconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onCloseClick,
                modifier = Modifier
                    .size(36.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(Res.string.action_close),
                    tint = customColors.textBody,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}