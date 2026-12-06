package org.beem.tastymap.ui.detailsheet.model

import org.beem.tastymap.place.model.review.UserReviewSummaryDto

data class UserReviewPromptState(
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    val userOwnReview: UserReviewSummaryDto? = null,
    val quickReviewUserName: String = "Sen",
    val quickReviewAvatarUrl: String? = null,
    val quickReviewScore: Double = 0.0
)