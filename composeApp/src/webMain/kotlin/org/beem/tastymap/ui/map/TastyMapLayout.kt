package org.beem.tastymap.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.map.TastyMapComponent
import org.beem.tastymap.map.TastyMapOverlays
import org.beem.tastymap.map.TastyMapState
import org.beem.tastymap.search.state.SearchIntent
import org.beem.tastymap.search.state.SearchUiState
import org.beem.tastymap.ui.detailsheet.TastyDetailSheet
import org.beem.tastymap.ui.map.components.ActiveRouteBottomCard
import org.beem.tastymap.ui.map.components.SearchThisAreaChip
import org.beem.tastymap.ui.map.states.MapUiState
import org.beem.tastymap.ui.map.states.SearchChipState
import org.beem.tastymap.ui.map.web.WebMapPanel
import org.beem.tastymap.ui.search.TastySearchOverlay
import org.beem.tastymap.ui.theme.LocalCustomColors

@Composable
actual fun TastyMapLayout(
    mapUrl: String,
    mapState: TastyMapState,
    uiState: MapUiState,
    searchUiState: SearchUiState,
    isSearchingActive: Boolean,
    collapseSheetTrigger: Int,
    onSearchIntent: (SearchIntent) -> Unit,
    onFabClicked: () -> Unit,
    onSearchThisAreaClicked: () -> Unit,
    onCloseRoute: () -> Unit,
    onDismissDetail: () -> Unit,
    onDirectionsClick: (Restaurant) -> Unit
) {
    val customColors = LocalCustomColors.current
    val latestOnDismissDetail by rememberUpdatedState(onDismissDetail)
    val divider = customColors.borderStrong

    val panelBrush = Brush.verticalGradient(
        colors = listOf(
            customColors.surface,
            customColors.surfaceVariant.copy(alpha = 0.7f),
            customColors.surface
        )
    )

    DisposableEffect(Unit) {
        onDispose {
            TastyMapOverlays.hideCompactPreview()
            TastyMapOverlays.hideSearchChip()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isDesktopSplit = maxWidth >= 840.dp

        SearchThisAreaChip(
            state = if (isSearchingActive) SearchChipState.HIDDEN else uiState.searchChipState,
            onClick = onSearchThisAreaClicked
        )

        LaunchedEffect(isDesktopSplit, uiState.activeRestaurant) {
            val restaurant = uiState.activeRestaurant
            if (!isDesktopSplit && restaurant != null) {
                TastyMapOverlays.showCompactPreview(
                    name = restaurant.name,
                    category = restaurant.category,
                    address = restaurant.address,
                    lat = restaurant.latitude,
                    lng = restaurant.longitude,
                    onDismiss = { latestOnDismissDetail() }
                )
            } else {
                TastyMapOverlays.hideCompactPreview()
            }
        }

        // Tek sabit Row: Harita 840dp eşiğinde DOM'dan asla sökülmez
        Row(modifier = Modifier.fillMaxSize()) {
            if (isDesktopSplit) {
                Row(
                    modifier = Modifier
                        .width(380.dp)
                        .fillMaxHeight()
                        .background(panelBrush)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        WebMapPanel(
                            name = uiState.name,
                            searchUiState = searchUiState,
                            onSearchIntent = onSearchIntent,
                            isSearchActive = isSearchingActive,
                            detailContent = uiState.activeRestaurant?.let { activeRestaurant ->
                                {
                                    TastyDetailSheet(
                                        restaurant = activeRestaurant,
                                        onDismiss = onDismissDetail,
                                        collapseToPeekTrigger = collapseSheetTrigger,
                                        onDirectionsClick = { onDirectionsClick(activeRestaurant) }
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )

                        ActiveRouteBottomCard(
                            routeState = uiState.activeRoute,
                            onCloseRoute = onCloseRoute,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    VerticalDivider(color = divider)
                }
            }

            key("tasty_map_view") {
                TastyMapComponent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    mapUrl = mapUrl,
                    state = mapState,
                    userLocation = uiState.userLocation,
                    isVisible = true,
                    onFabClicked = onFabClicked
                )
            }
        }
    }
}