package org.beem.tastymap.ui.report

import org.jetbrains.compose.resources.StringResource

data class ReportUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val isBlocking: Boolean = false,
    val isBlocked: Boolean = false,
    val errorMessage: String? = null,
)
