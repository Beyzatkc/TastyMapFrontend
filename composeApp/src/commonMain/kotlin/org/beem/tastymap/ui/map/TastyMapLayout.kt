package org.beem.tastymap.ui.map

import androidx.compose.runtime.Composable
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.map.TastyMapState
import org.beem.tastymap.search.state.SearchIntent
import org.beem.tastymap.search.state.SearchUiState
import org.beem.tastymap.ui.map.states.MapUiState

@Composable
expect fun TastyMapLayout(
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
)