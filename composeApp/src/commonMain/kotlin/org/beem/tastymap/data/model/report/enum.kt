package org.beem.tastymap.data.model.report

import kotlinx.serialization.Serializable

@Serializable
enum class ReportTargetType {
    USER,
    POST,
    COMMENT
}

@Serializable
enum class ReportReason {
    SPAM,
    IMPERSONATION,
    INAPPROPRIATE_CONTENT,
    HARASSMENT,
    SCAM,
    FALSE_INFO,
    OTHER
}
