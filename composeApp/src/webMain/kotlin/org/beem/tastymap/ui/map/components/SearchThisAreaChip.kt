package org.beem.tastymap.ui.map.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import org.beem.tastymap.map.TastyMapOverlays
import org.beem.tastymap.ui.map.states.SearchChipState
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
    val latestOnClick by rememberUpdatedState(onClick)

    val label = when (state) {
        SearchChipState.LOADING -> stringResource(Res.string.map_search_area_loading)
        SearchChipState.SUCCESS -> stringResource(Res.string.map_search_area_success)
        SearchChipState.ERROR -> stringResource(Res.string.map_search_area_error)
        SearchChipState.ACTIONABLE -> stringResource(Res.string.map_search_area_action)
        SearchChipState.HIDDEN -> ""
    }

    LaunchedEffect(state, label) {
        if (state == SearchChipState.HIDDEN) {
            TastyMapOverlays.hideSearchChip()
        } else {
            TastyMapOverlays.updateSearchChip(
                stateName = state.name,
                label = label,
                onClick = { latestOnClick() }
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            TastyMapOverlays.hideSearchChip()
        }
    }
}