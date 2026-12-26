package org.beem.tastymap.data.model.ai.summary

import kotlinx.serialization.Serializable

@Serializable
enum class AiSummaryStatus {
    READY,
    PROCESSING,
    INSUFFICIENT_DATA
}

@Serializable
data class AiSummaryResponse(
    val status: AiSummaryStatus,
    val summaryText: String? = null
)