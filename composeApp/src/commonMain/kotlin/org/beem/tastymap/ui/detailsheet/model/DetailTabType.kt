package org.beem.tastymap.ui.detailsheet.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.tab_hours
import tastymap.composeapp.generated.resources.tab_menu
import tastymap.composeapp.generated.resources.tab_overview
import tastymap.composeapp.generated.resources.tab_reviews
import tastymap.composeapp.generated.resources.tab_stats

enum class DetailTabType(
    val titleRes: StringResource,
    val icon: ImageVector
) {
    OVERVIEW(
        titleRes = Res.string.tab_overview,
        icon = Icons.Rounded.RateReview
    ),
    REVIEWS(
        titleRes = Res.string.tab_reviews,
        icon = Icons.Rounded.RateReview
    ),
    STATS(
        titleRes = Res.string.tab_stats,
        icon = Icons.Rounded.BarChart
    ),
    HOURS(
        titleRes = Res.string.tab_hours,
        icon = Icons.Rounded.AccessTime
    ),
    MENU(
        titleRes = Res.string.tab_menu,
        icon = Icons.Rounded.RestaurantMenu
    );

    @Composable
    fun title(): String = stringResource(titleRes)
}