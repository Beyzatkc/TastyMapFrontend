package org.beem.tastymap.ui.map.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.map.states.SearchChipState
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.map_search_area_action
import tastymap.composeapp.generated.resources.map_search_area_error
import tastymap.composeapp.generated.resources.map_search_area_loading
import tastymap.composeapp.generated.resources.map_search_area_success

@Composable
actual fun SearchThisAreaChip(
    state: SearchChipState,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val isVisible = state != SearchChipState.HIDDEN
    val isInteractive = state == SearchChipState.ACTIONABLE

    val tintColor by animateColorAsState(
        targetValue = when (state) {
            SearchChipState.SUCCESS -> customColors.success
            SearchChipState.ERROR -> customColors.error
            else -> customColors.gourmetOrange
        },
        animationSpec = tween(300),
        label = "ChipTintColor"
    )

    val borderColor by animateColorAsState(
        targetValue = when (state) {
            SearchChipState.SUCCESS -> customColors.success.copy(alpha = 0.5f)
            SearchChipState.ERROR -> customColors.error.copy(alpha = 0.5f)
            else -> customColors.borderLight
        },
        animationSpec = tween(300),
        label = "ChipBorderColor"
    )

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        Surface(
            onClick = { if (isInteractive) onClick() },
            enabled = isInteractive,
            modifier = if (isInteractive) {
                Modifier.pointerHoverIcon(PointerIcon.Hand)
            } else {
                Modifier
            },
            shape = RoundedCornerShape(24.dp),
            color = customColors.surface,
            shadowElevation = if (customColors.isDark) 2.dp else 6.dp,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // İkon Animasyonu
                AnimatedContent(
                    targetState = state,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "ChipIconAnimation"
                ) { targetState ->
                    when (targetState) {
                        SearchChipState.LOADING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = tintColor
                            )
                        }
                        SearchChipState.SUCCESS -> {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = tintColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        SearchChipState.ERROR -> {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = tintColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = tintColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Metin Animasyonu
                AnimatedContent(
                    targetState = state,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "ChipTextAnimation"
                ) { targetState ->
                    val text = when (targetState) {
                        SearchChipState.LOADING -> stringResource(Res.string.map_search_area_loading)
                        SearchChipState.SUCCESS -> stringResource(Res.string.map_search_area_success)
                        SearchChipState.ERROR -> stringResource(Res.string.map_search_area_error)
                        else -> stringResource(Res.string.map_search_area_action)
                    }

                    val textColor = when (targetState) {
                        SearchChipState.SUCCESS -> customColors.success
                        SearchChipState.ERROR -> customColors.error
                        else -> customColors.textPrimary
                    }

                    Text(
                        text = text,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}