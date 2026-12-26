package org.beem.tastymap.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.map.TastyMapComponent
import org.beem.tastymap.map.TastyMapState
import org.beem.tastymap.search.state.SearchIntent
import org.beem.tastymap.search.state.SearchUiState
import org.beem.tastymap.ui.detailsheet.TastyDetailSheet
import org.beem.tastymap.ui.map.components.ActiveRouteBottomCard
import org.beem.tastymap.ui.map.components.SearchThisAreaChip
import org.beem.tastymap.ui.map.states.MapUiState
import org.beem.tastymap.ui.map.states.SearchChipState
import org.beem.tastymap.ui.search.TastySearchOverlay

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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        TastyMapComponent(
            modifier = Modifier.fillMaxSize(),
            mapUrl = mapUrl,
            state = mapState,
            userLocation = uiState.userLocation,
            onFabClicked = onFabClicked
        )

        TastySearchOverlay(
            onIntent = onSearchIntent,
            uiState = searchUiState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        SearchThisAreaChip(
            state = if (isSearchingActive) SearchChipState.HIDDEN else uiState.searchChipState,
            onClick = onSearchThisAreaClicked,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
        )

        ActiveRouteBottomCard(
            routeState = uiState.activeRoute,
            onCloseRoute = onCloseRoute,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        uiState.activeRestaurant?.let { restaurant ->
            TastyDetailSheet(
                restaurant = restaurant,
                onDismiss = onDismissDetail,
                collapseToPeekTrigger = collapseSheetTrigger,
                onDirectionsClick = { onDirectionsClick(restaurant) }
            )
        }
    }
}