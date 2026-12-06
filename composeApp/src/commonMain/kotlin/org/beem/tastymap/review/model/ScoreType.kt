package org.beem.tastymap.review.model

import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.score_type_cleanliness
import tastymap.composeapp.generated.resources.score_type_hospitality
import tastymap.composeapp.generated.resources.score_type_interior_design
import tastymap.composeapp.generated.resources.score_type_location
import tastymap.composeapp.generated.resources.score_type_overall
import tastymap.composeapp.generated.resources.score_type_price_performance
import tastymap.composeapp.generated.resources.score_type_service
import tastymap.composeapp.generated.resources.score_type_taste
import tastymap.composeapp.generated.resources.score_type_waiting_time

@Serializable
enum class ScoreType(
    val displayNameRes: StringResource
) {
    OVERALL(Res.string.score_type_overall),
    TASTE(Res.string.score_type_taste),
    WAITING_TIME(Res.string.score_type_waiting_time),
    SERVICE(Res.string.score_type_service),
    HOSPITALITY(Res.string.score_type_hospitality),
    PRICE_PERFORMANCE(Res.string.score_type_price_performance),
    CLEANLINESS(Res.string.score_type_cleanliness),
    LOCATION(Res.string.score_type_location),
    INTERIOR_DESIGN(Res.string.score_type_interior_design);

    @Composable
    fun displayName(): String = stringResource(displayNameRes)
}