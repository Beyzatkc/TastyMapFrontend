package org.beem.tastymap.ui.report

import org.jetbrains.compose.resources.StringResource

data class ReportUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
)
