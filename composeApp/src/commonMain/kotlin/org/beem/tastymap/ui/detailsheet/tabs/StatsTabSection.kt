package org.beem.tastymap.ui.detailsheet.tabs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.core.util.toHighlightUiModels
import org.beem.tastymap.place.model.details.PlaceDetailsResult
import org.beem.tastymap.review.model.ScoreType
import org.beem.tastymap.ui.components.TastyProgressBar
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.stats_criteria_title
import tastymap.composeapp.generated.resources.stats_empty_description
import tastymap.composeapp.generated.resources.stats_empty_title
import tastymap.composeapp.generated.resources.stats_highlights_title
import tastymap.composeapp.generated.resources.stats_review_count_format
import tastymap.composeapp.generated.resources.stats_score_out_of_five_format
import tastymap.composeapp.generated.resources.stats_vote_count_format

fun LazyListScope.statsTabSection(
    modifier: Modifier = Modifier,
    details: PlaceDetailsResult?,
    fontFamily: FontFamily
) {
    val stats = details?.stats
    val totalReviews = stats?.totalReviewCount ?: 0

    if (totalReviews == 0) {
        item {
            val customColors = LocalCustomColors.current
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = customColors.surfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = customColors.textSecondary,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = stringResource(Res.string.stats_empty_title),
                        fontFamily = fontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = customColors.textPrimary
                    )
                    Text(
                        text = stringResource(Res.string.stats_empty_description),
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                        color = customColors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    // 1. Genel Puan & Yıldız Dağılımı Kartı
    item {
        val customColors = LocalCustomColors.current
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = customColors.surfaceVariant,
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(0.38f)
                ) {
                    Text(
                        text = "${stats?.overallRating ?: 0.0}",
                        fontFamily = fontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = customColors.textPrimary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { index ->
                            val starScore = stats?.overallRating ?: 0.0
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (index < starScore.toInt()) customColors.accentAmber else customColors.borderStrong.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(Res.string.stats_review_count_format, totalReviews),
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        color = customColors.textTertiary
                    )
                }

                Column(
                    modifier = Modifier.weight(0.62f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (5 downTo 1).forEach { star ->
                        val count = stats?.starDistribution?.get(star) ?: 0
                        val progress = if (totalReviews > 0) count.toFloat() / totalReviews else 0f

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$star",
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = customColors.textSecondary
                            )
                            TastyProgressBar(
                                progress = progress,
                                height = 4.dp,
                                activeColor = customColors.navy,
                                trackColor = customColors.borderLight,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count",
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                color = customColors.textTertiary,
                                modifier = Modifier.width(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // 2. Öne Çıkan Özellikler Rozetleri
    if (stats != null && stats.highlights.isNotEmpty()) {
        item {
            val customColors = LocalCustomColors.current
            val highlightUiModels = stats.highlights.toHighlightUiModels()

            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.stats_highlights_title),
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = customColors.textPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    highlightUiModels.forEach { badge ->
                        Surface(
                            color = customColors.gourmetOrange.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = customColors.gourmetOrange,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = badge.content,
                                    fontFamily = fontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = customColors.gourmetOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Kriter Bazlı Dağılım Çubukları
    val criteriaList = stats?.criteriaMetrics?.filter { it.type != ScoreType.OVERALL } ?: emptyList()
    if (criteriaList.isNotEmpty()) {
        item {
            val customColors = LocalCustomColors.current
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.stats_criteria_title),
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = customColors.textPrimary
                )

                criteriaList.forEach { metric ->
                    val displayName = metric.type.displayName()
                    val score = metric.averageScore.toFloat()

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = displayName,
                                    fontFamily = fontFamily,
                                    fontSize = 13.sp,
                                    color = customColors.textPrimary
                                )
                                Text(
                                    text = stringResource(Res.string.stats_vote_count_format, metric.count),
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    color = customColors.textTertiary
                                )
                            }
                            Text(
                                text = stringResource(Res.string.stats_score_out_of_five_format, metric.averageScore),
                                fontFamily = fontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = customColors.navy
                            )
                        }
                        TastyProgressBar(
                            progress = (score / 5.0f),
                            height = 4.dp,
                            activeColor = customColors.navy,
                            trackColor = customColors.borderLight,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}