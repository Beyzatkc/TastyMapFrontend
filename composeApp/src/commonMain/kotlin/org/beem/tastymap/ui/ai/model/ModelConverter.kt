package org.beem.tastymap.ui.ai.model

import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.data.model.ai.HydratedPlaceCardDto
import org.beem.tastymap.data.model.ai.QuotaFeedbackPayloadDto
import org.beem.tastymap.data.model.ai.UserQuotaStatusDto


fun UserQuotaStatusDto.toUiState() = AiQuotaState(
    dailyLimit = dailyLimit,
    usedToday = usedToday,
    remainingTokens = remainingTokens,
    remainingPercentage = remainingPercentage,
    hasQuota = hasQuota,
    resetDate = resetDate
)

fun AiQuotaState.updateFromStream(payload: QuotaFeedbackPayloadDto): AiQuotaState {
    val activeLimit = if (payload.dailyTokenLimit > 0) payload.dailyTokenLimit else dailyLimit
    val newRemaining = (activeLimit - payload.tokensUsedToday).coerceAtLeast(0)

    return copy(
        dailyLimit = activeLimit,
        usedToday = payload.tokensUsedToday,
        remainingTokens = newRemaining,
        remainingPercentage = payload.remainingPercentage.coerceIn(0.0, 100.0),
        hasQuota = newRemaining > 0
    )
}

fun HydratedPlaceCardDto.toRestaurantOrNull(): Restaurant? {
    val validPlaceId = placeId?.takeIf { it.isNotBlank() } ?: return null
    val lat = latitude ?: return null
    val lng = longitude ?: return null

    return Restaurant(
        id = validPlaceId,
        name = name,
        address = vicinity.orEmpty(),
        latitude = lat,
        longitude = lng,
        rating = tastyMapRating ?: googleRating,
        status = businessStatus.orEmpty(),
        category = "restaurant"
    )
}