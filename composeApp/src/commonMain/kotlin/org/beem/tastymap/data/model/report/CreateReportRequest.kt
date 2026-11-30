package org.beem.tastymap.data.model.report

import kotlinx.serialization.Serializable

@Serializable
data class CreateReportRequest(
    val targetId: Long,
    val targetType: ReportTargetType,
    val reason: ReportReason,
    val description: String? = null
)