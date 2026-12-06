package org.beem.tastymap.core.util

import androidx.compose.runtime.Composable
import org.beem.tastymap.place.model.details.HighlightUiModel
import org.beem.tastymap.review.model.ScoreType
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.business_status_closed_permanently
import tastymap.composeapp.generated.resources.business_status_closed_temporarily
import tastymap.composeapp.generated.resources.business_status_operational
import tastymap.composeapp.generated.resources.business_status_unknown
import tastymap.composeapp.generated.resources.highlight_trending_suffix

@Composable
fun String.toBusinessStatusText(): String {
    return when (this.uppercase()) {
        "OPERATIONAL" -> stringResource(Res.string.business_status_operational)
        "CLOSED_TEMPORARILY" -> stringResource(Res.string.business_status_closed_temporarily)
        "CLOSED_PERMANENTLY" -> stringResource(Res.string.business_status_closed_permanently)
        else -> if (this.isNotBlank()) this else stringResource(Res.string.business_status_unknown)
    }
}

@Composable
fun parseHighlight(rawText: String): HighlightUiModel? {
    // "INTERIOR_DESIGN Öne Çıkıyor" -> split(" ", limit = 2)
    val parts = rawText.trim().split(" ", limit = 2)
    if (parts.isEmpty()) return null

    val rawEnum = parts[0]
    val defaultSuffix = stringResource(Res.string.highlight_trending_suffix)
    val parsedSuffix = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
    val suffix = when {
        parsedSuffix == null -> defaultSuffix
        parsedSuffix.equals("Öne Çıkıyor", ignoreCase = true) ||
                parsedSuffix.equals("Trending", ignoreCase = true) -> defaultSuffix
        else -> parsedSuffix
    }

    val scoreType = runCatching { ScoreType.valueOf(rawEnum) }.getOrNull()
        ?: return null

    val localizedTitle = scoreType.displayName()

    return HighlightUiModel(
        type = scoreType,
        title = localizedTitle,
        subtitle = suffix,
        content = "$localizedTitle $suffix"
    )
}

@Composable
fun List<String>.toHighlightUiModels(): List<HighlightUiModel> {
    return this.mapNotNull { parseHighlight(it) }
}