package org.beem.tastymap.ui.map.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.util.formatOneDecimal
import org.beem.tastymap.map.model.ActiveRouteState
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_close_route
import tastymap.composeapp.generated.resources.route_calculating
import tastymap.composeapp.generated.resources.route_distance_km
import tastymap.composeapp.generated.resources.route_distance_m
import tastymap.composeapp.generated.resources.route_duration_hour
import tastymap.composeapp.generated.resources.route_duration_hour_min
import tastymap.composeapp.generated.resources.route_duration_min
import tastymap.composeapp.generated.resources.route_fastest_selected
import kotlin.math.roundToInt

@Composable
actual fun ActiveRouteBottomCard(
    routeState: ActiveRouteState,
    onCloseRoute: () -> Unit,
    modifier: Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    AnimatedVisibility(
        visible = routeState is ActiveRouteState.Active || routeState is ActiveRouteState.Loading,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = customColors.borderStrong)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                color = customColors.surfaceVariant,
                border = BorderStroke(1.dp, customColors.borderLight)
            ) {
                when (routeState) {
                    is ActiveRouteState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = customColors.gourmetOrange,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = stringResource(Res.string.route_calculating),
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = customColors.textPrimary
                            )
                        }
                    }

                    is ActiveRouteState.Active -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(customColors.gourmetOrange.copy(alpha = 0.14f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsCar,
                                        contentDescription = null,
                                        tint = customColors.gourmetOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = formatWebRouteDuration(routeState.durationSeconds),
                                            fontFamily = fontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = customColors.gourmetOrange
                                        )
                                        Text(
                                            text = "(${formatWebRouteDistance(routeState.distanceMeters)})",
                                            fontFamily = fontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = customColors.textSecondary
                                        )
                                    }
                                    Text(
                                        text = stringResource(Res.string.route_fastest_selected),
                                        fontFamily = fontFamily,
                                        fontSize = 11.sp,
                                        color = customColors.textSecondary
                                    )
                                }
                            }

                            IconButton(
                                onClick = onCloseRoute,
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(customColors.surface, CircleShape)
                                    .pointerHoverIcon(PointerIcon.Hand)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(Res.string.action_close_route),
                                    tint = customColors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun formatWebRouteDuration(durationSeconds: Double): String {
    val totalMinutes = (durationSeconds / 60.0).roundToInt().coerceAtLeast(1)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> stringResource(Res.string.route_duration_hour_min, hours, minutes)
        hours > 0 -> stringResource(Res.string.route_duration_hour, hours)
        else -> stringResource(Res.string.route_duration_min, totalMinutes)
    }
}

@Composable
private fun formatWebRouteDistance(distanceMeters: Double): String {
    return if (distanceMeters < 1000.0) {
        stringResource(Res.string.route_distance_m, distanceMeters.roundToInt())
    } else {
        val km = (distanceMeters / 1000.0).formatOneDecimal('.')
        stringResource(Res.string.route_distance_km, km)
    }
}