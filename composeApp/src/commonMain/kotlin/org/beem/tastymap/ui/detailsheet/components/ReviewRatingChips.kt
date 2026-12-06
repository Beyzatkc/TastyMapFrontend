package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.review.model.ScoreDto
import org.beem.tastymap.review.model.ScoreType
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily

@Composable
fun ReviewRatingChips(
    subScores: List<ScoreDto>,
    modifier: Modifier = Modifier
) {
    val visibleScore = subScores.filter { it.type != ScoreType.OVERALL }

    if (visibleScore.isEmpty()) return

    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        visibleScore.forEachIndexed { index, scoreItem ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${scoreItem.type.displayName()}:",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = customColors.textPrimary
                )
                Text(
                    text = "${scoreItem.score}",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = customColors.navy
                )
                if (index < visibleScore.lastIndex) {
                    VerticalDivider(
                        modifier = Modifier.height(12.dp),
                        thickness = 1.dp,
                        color = customColors.textPrimary
                    )
                }
            }
        }
    }
}