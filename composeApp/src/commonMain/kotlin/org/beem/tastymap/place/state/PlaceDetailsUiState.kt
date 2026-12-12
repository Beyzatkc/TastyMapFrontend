package org.beem.tastymap.place.state

import org.beem.tastymap.place.model.details.PlaceDetailsResult

data class PlaceDetailsUiState(
    val nameAndSurname: String = "",
    val userProfile: String? = null,
    val isLoading: Boolean = false,
    val details: PlaceDetailsResult? = null,
    val errorMessage: String? = null,
    val quickScore: Double = 0.0,
    val isAddReviewOpen: Boolean = false,

    val isVisited: Boolean = false,
    val isTogglingVisited: Boolean = false,

    val isOpen: Boolean = false,
    val closingTime: String? = null,

    val isAiSummaryLoading: Boolean = false,
    val aiSummaryText: String? = null,
    val aiSummaryError: String? = null
)