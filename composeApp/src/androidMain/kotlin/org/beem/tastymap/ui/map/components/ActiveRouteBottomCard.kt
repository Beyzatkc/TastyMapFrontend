package org.beem.tastymap.ui.map.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            color = customColors.surface,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, customColors.borderLight)
        ) {
            when (routeState) {
                is ActiveRouteState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = customColors.gourmetOrange,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = stringResource(Res.string.route_calculating),
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = customColors.textPrimary
                        )
                    }
                }

                is ActiveRouteState.Active -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Sol Taraf: İkon + Süre ve Mesafe Bilgisi
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(customColors.navy.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsCar,
                                    contentDescription = null,
                                    tint = customColors.navy,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val formattedDuration = formatRouteDuration(routeState.durationSeconds)
                                    val formattedDistance = formatRouteDistance(routeState.distanceMeters)
                                    Text(
                                        text = formattedDuration,
                                        fontFamily = fontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = customColors.gourmetOrange
                                    )
                                    Text(
                                        text = "($formattedDistance)",
                                        fontFamily = fontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = customColors.textSecondary
                                    )
                                }
                                Text(
                                    text = stringResource(Res.string.route_fastest_selected),
                                    fontFamily = fontFamily,
                                    fontSize = 12.sp,
                                    color = customColors.textSecondary
                                )
                            }
                        }

                        // Sağ Taraf: Rotayı Kapat (X) Butonu
                        IconButton(
                            onClick = onCloseRoute,
                            modifier = Modifier
                                .size(36.dp)
                                .background(customColors.surfaceVariant, CircleShape)
                                .pointerHoverIcon(PointerIcon.Hand)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(Res.string.action_close_route),
                                tint = customColors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}


@Composable
fun formatRouteDuration(durationSeconds: Double): String {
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
fun formatRouteDistance(distanceMeters: Double): String {
    return if (distanceMeters < 1000.0) {
        stringResource(Res.string.route_distance_m, distanceMeters.roundToInt())
    } else {
        val km = (distanceMeters / 1000.0).formatOneDecimal('.')
        stringResource(Res.string.route_distance_km, km)
    }
}