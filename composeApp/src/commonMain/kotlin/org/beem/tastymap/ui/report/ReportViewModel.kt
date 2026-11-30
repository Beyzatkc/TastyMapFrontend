package org.beem.tastymap.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.beem.tastymap.core.network.ResultWrapper
import org.beem.tastymap.data.model.report.CreateReportRequest
import org.beem.tastymap.data.model.report.ReportReason
import org.beem.tastymap.data.model.report.ReportTargetType
import org.beem.tastymap.data.repository.ReportRepository

class ReportViewModel(
    private val reportRepository: ReportRepository
): ViewModel(){
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState = _uiState.asStateFlow()

    fun createReport(targetId: Long, targetType: ReportTargetType, reason: ReportReason, description: String){
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                )
            }
            val request = CreateReportRequest(
                targetId = targetId,
                targetType = targetType,
                reason = reason,
                description = description.trim().ifBlank { null }
            )
            when (val result = reportRepository.createReport(request)) {
                is ResultWrapper.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true
                        )
                    }
                }
                is ResultWrapper.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }
    fun resetState() {
        _uiState.value = ReportUiState()
    }
    fun clearMessageError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}