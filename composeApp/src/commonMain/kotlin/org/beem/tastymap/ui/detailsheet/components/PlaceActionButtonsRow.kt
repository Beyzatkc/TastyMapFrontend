package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_directions
import tastymap.composeapp.generated.resources.action_went
import tastymap.composeapp.generated.resources.action_went_active

@Composable
fun PlaceActionButtonsRow(
    isVisited: Boolean,
    isTogglingVisited: Boolean,
    onDirectionsClick: () -> Unit,
    onVisitedClick: () -> Unit,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    val visitedBgColor by animateColorAsState(
        targetValue = if (isVisited) customColors.accentEmerald.copy(alpha = 0.14f) else customColors.surfaceVariant
    )
    val visitedContentColor by animateColorAsState(
        targetValue = if (isVisited) customColors.accentEmerald else customColors.textPrimary
    )

    val directionsLabel = stringResource(Res.string.action_directions)
    val visitedLabel = stringResource(if (isVisited) Res.string.action_went_active else Res.string.action_went)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onDirectionsClick,
            shape = CircleShape,
            color = customColors.gourmetOrange,
            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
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

        Surface(
            onClick = onVisitedClick,
            enabled = !isTogglingVisited,
            shape = CircleShape,
            color = visitedBgColor,
            modifier = if (!isTogglingVisited) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isTogglingVisited) {
                    CircularProgressIndicator(
                        color = visitedContentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isVisited) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = visitedLabel,
                        tint = visitedContentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = visitedLabel,
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    fontWeight = if (isVisited) FontWeight.SemiBold else FontWeight.Medium,
                    color = visitedContentColor
                )
            }
        }
    }
}