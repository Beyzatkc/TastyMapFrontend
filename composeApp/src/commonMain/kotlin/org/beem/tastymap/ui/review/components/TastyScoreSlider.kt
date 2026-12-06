package org.beem.tastymap.ui.review.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TastyScoreSlider(
    title: String,
    score: Double, // 0.0 - 5.0
    onScoreChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    val isEvaluated = score > 0.0
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Başlık ve Rozet
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                fontWeight = if (isEvaluated) FontWeight.Bold else FontWeight.Medium,
                color = if (isEvaluated) customColors.textPrimary else customColors.textSecondary
            )

            // Kartlardakiyle aynı tonlara sahip rozet
            Surface(
                color = customColors.surfaceVariant,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.widthIn(min = 44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isEvaluated) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = customColors.accentAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$score",
                            fontFamily = fontFamily,
                            color = customColors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            text = "-",
                            fontFamily = fontFamily,
                            color = customColors.textTertiary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Dokunulabilir ve Sürüklenebilir Slider
        Slider(
            value = score.toFloat(),
            onValueChange = { rawValue ->
                val stepped = (rawValue * 2).roundToInt() / 2.0
                onScoreChange(stepped)
            },
            valueRange = 0f..5f,
            steps = 9, // 0.0, 0.5, 1.0, 1.5 ... 5.0
            interactionSource = interactionSource,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .background(customColors.surface, shape = CircleShape)
                        .border(
                            width = 2.5.dp,
                            color = if (isEvaluated) customColors.navy else customColors.borderStrong.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(4.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = customColors.navy,
                        inactiveTrackColor = customColors.borderLight,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        )
    }
}