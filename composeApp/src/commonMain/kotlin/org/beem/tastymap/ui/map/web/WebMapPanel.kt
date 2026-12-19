package org.beem.tastymap.ui.map.web

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.beem.tastymap.search.model.SearchVenue
import org.beem.tastymap.search.state.SearchIntent
import org.beem.tastymap.search.state.SearchUiState
import org.beem.tastymap.ui.search.TastySearchOverlay
import org.beem.tastymap.ui.search.TastySearchOverlayDefaults
import org.beem.tastymap.ui.search.TastySearchOverlayStyle
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.TastyTheme


@Composable
fun WebMapPanel(
    name: String? = null,
    searchUiState: SearchUiState,
    onSearchIntent: (SearchIntent) -> Unit,
    modifier: Modifier = Modifier,
    isSearchActive: Boolean = searchUiState.isDropdownVisible && searchUiState.results.isNotEmpty(),
    detailContent: (@Composable () -> Unit)? = null
) {
    val customColors = LocalCustomColors.current
    val panelBrush = if (customColors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                customColors.surface,
                customColors.background,
                customColors.surface
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                customColors.surface,
                customColors.surface
            )
        )
    }

    val ambientGlow = Brush.radialGradient(
        colors = listOf(
            customColors.gourmetOrange.copy(alpha = if (customColors.isDark) 0.10f else 0.05f),
            Color.Transparent
        ),
        center = Offset(190f, 0f),
        radius = if (customColors.isDark) 520f else 380f
    )

    Column(
        modifier = modifier
            .background(panelBrush)
            .background(ambientGlow),
    ) {
        TastySearchOverlay(
            modifier = Modifier
                .fillMaxWidth(),
            uiState = searchUiState,
            onIntent = onSearchIntent,
            style = TastySearchOverlayDefaults.webStyle().copy(
                collapsedCornerRadius = 0.dp,
                expandedCornerRadius = 0.dp,
                borderColor = Color.Transparent,
                resultsMaxHeight = if (isSearchActive) 740.dp else 360.dp
            )
        )

        HorizontalDivider(
            thickness = 0.8.dp,
            color = customColors.borderLight.copy(alpha = 0.75f)
        )

        AnimatedContent(
            targetState = isSearchActive,
            transitionSpec = {
                (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 14 }) togetherWith
                        (fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                                slideOutVertically(tween(160, easing = FastOutSlowInEasing)) { -it / 18 })
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "web_panel_search_transition"
        ) { searching ->
            if (searching) {
                Box(modifier = Modifier.fillMaxSize())
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (detailContent != null) {
                        detailContent()
                    } else {
                        WebMapEmptyPanel(
                            userName = name,
                            onQuickSearch = { query ->
                                onSearchIntent(SearchIntent.QueryChanged(query))
                            }
                        )
                    }
                }
            }
        }
    }
}


private val mockSearchVenues = listOf(
    SearchVenue(
        id = 1L,
        placeId = "mock_place_1",
        name = "Tiritçi Mithat",
        vicinity = "Aziziye Mah., İstanbul Cad. No:26, Karatay",
        lat = 37.8715,
        lng = 32.4998,
        googleRating = 4.6,
        tastyMapRating = 4.9
    ),
    SearchVenue(
        id = 2L,
        placeId = "mock_place_2",
        name = "Kahve Durağı Selçuklu",
        vicinity = "Bosna Hersek Mah., Osmanlı Cad., Selçuklu",
        lat = 37.9984,
        lng = 32.5172,
        googleRating = 4.4,
        tastyMapRating = null
    ),
    SearchVenue(
        id = 3L,
        placeId = "mock_place_3",
        name = "Halk Etliekmek & Fırın Kebap Salonu Merkez Şube",
        vicinity = "Ferhuniye Mah., Müneccimbaşı Sok., Selçuklu",
        lat = 37.8742,
        lng = 32.4871,
        googleRating = 4.7,
        tastyMapRating = 4.8
    ),
    SearchVenue(
        id = 4L,
        placeId = "mock_place_4",
        name = "Taş Fırın Unlu Mamülleri",
        vicinity = "Yazır Mah., Dr. Sıddık Özmerzifonlu Cad.",
        lat = 37.9511,
        lng = 32.5094,
        googleRating = 4.1,
        tastyMapRating = null
    ),
    SearchVenue(
        id = 5L,
        placeId = "mock_place_5",
        name = "Tiritçi Mithat",
        vicinity = "Aziziye Mah., İstanbul Cad. No:26, Karatay",
        lat = 37.8715,
        lng = 32.4998,
        googleRating = 4.6,
        tastyMapRating = 4.9
    ),
    SearchVenue(
        id = 6L,
        placeId = "mock_place_6",
        name = "Kahve Durağı Selçuklu",
        vicinity = "Bosna Hersek Mah., Osmanlı Cad., Selçuklu",
        lat = 37.9984,
        lng = 32.5172,
        googleRating = 4.4,
        tastyMapRating = null
    ),
    SearchVenue(
        id = 7L,
        placeId = "mock_place_7",
        name = "Halk Etliekmek & Fırın Kebap Salonu Merkez Şube",
        vicinity = "Ferhuniye Mah., Müneccimbaşı Sok., Selçuklu",
        lat = 37.8742,
        lng = 32.4871,
        googleRating = 4.7,
        tastyMapRating = 4.8
    ),
    SearchVenue(
        id = 8L,
        placeId = "mock_place_8",
        name = "Taş Fırın Unlu Mamülleri",
        vicinity = "Yazır Mah., Dr. Sıddık Özmerzifonlu Cad.",
        lat = 37.9511,
        lng = 32.5094,
        googleRating = 3.1,
        tastyMapRating = null
    )
)

private val empty = emptyList<SearchVenue>()

private val mockSearchList = empty

private val mockSearchUiState = SearchUiState(
    query = "kebap",
    results = mockSearchList,
    isLoading = false,
    isDropdownVisible = true
)

@Preview(name = "Web Panel - Light", widthDp = 380, heightDp = 820)
@Composable
private fun WebMapPanelLightPreview() {
    TastyTheme(useDarkTheme = false) {
        WebMapPanel(
            name = "Emrullah",
            searchUiState = mockSearchUiState,
            onSearchIntent = {},
            modifier = Modifier.fillMaxSize(),
            detailContent = null
        )
    }
}

@Preview(name = "Web Panel - Dark", widthDp = 380, heightDp = 820)
@Composable
private fun WebMapPanelDarkPreview() {
    TastyTheme(useDarkTheme = true) {
        WebMapPanel(
            name = "Emrullah",
            searchUiState = mockSearchUiState,
            onSearchIntent = {},
            modifier = Modifier.fillMaxSize(),
            detailContent = null
        )
    }
}