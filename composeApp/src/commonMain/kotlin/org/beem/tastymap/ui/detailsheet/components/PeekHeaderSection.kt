package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.place.state.PlaceDetailsUiState
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_close
import tastymap.composeapp.generated.resources.action_directions
import tastymap.composeapp.generated.resources.action_save
import tastymap.composeapp.generated.resources.action_saved
import tastymap.composeapp.generated.resources.action_went
import tastymap.composeapp.generated.resources.action_went_active

@Composable
fun PeekHeaderSection(
    restaurant: Restaurant,
    detailsUiState: PlaceDetailsUiState,
    modifier: Modifier = Modifier,
    isSaved: Boolean = false,
    isVisited: Boolean = false,
    isTogglingVisited: Boolean = false,
    onCloseClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onSaveClick: () -> Unit,
    onVisitedClick: () -> Unit = {}
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    val displayName = detailsUiState.details?.name ?: restaurant.name

    val saveIconColor by animateColorAsState(
        targetValue = if (isSaved) customColors.gourmetOrange else customColors.textBody
    )
    val visitedBgColor by animateColorAsState(
        targetValue = if (isVisited) customColors.accentEmerald.copy(alpha = 0.14f) else customColors.surfaceVariant
    )
    val visitedContentColor by animateColorAsState(
        targetValue = if (isVisited) customColors.accentEmerald else customColors.textPrimary
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Üst Satır: Başlık + Kaydet + Kapat
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = displayName,
                fontFamily = fontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = customColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onSaveClick,
                modifier = Modifier
                    .size(34.dp)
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
                    .size(34.dp)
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
        PlaceActionButtonsRow(
            isVisited = isVisited,
            isTogglingVisited = isTogglingVisited,
            onDirectionsClick = onDirectionsClick,
            onVisitedClick = onVisitedClick
        )
    }
}