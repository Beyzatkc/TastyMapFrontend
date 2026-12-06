package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.TastyTheme
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.action_show_less
import tastymap.composeapp.generated.resources.action_show_more
import tastymap.composeapp.generated.resources.ai_summary_title
import tastymap.composeapp.generated.resources.ic_sparkles

@Composable
fun TastyAiSummaryCard(
    summary: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    badgeLabel: String = stringResource(Res.string.ai_summary_title),
    collapsedMaxLines: Int = 3,
    initiallyExpanded: Boolean = false
) {
    if (summary.isBlank()) return

    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var isTruncated by remember { mutableStateOf(false) }

    val gourmetOrange = customColors.gourmetOrange

    val startAccent = if (customColors.isDark) {
        customColors.navy
    } else {
        customColors.navySoft
    }

    val backgroundBrush = Brush.linearGradient(
        colors = if (customColors.isDark) {
            listOf(
                startAccent.copy(alpha = 0.14f),
                startAccent.copy(alpha = 0.05f),
                gourmetOrange.copy(alpha = 0.12f)
            )
        } else {
            listOf(
                gourmetOrange.copy(alpha = 0.11f),
                customColors.accentAmber.copy(alpha = 0.05f),
                startAccent.copy(alpha = 0.08f)
            )
        },
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    val canExpand = isTruncated || isExpanded

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = shape)
            .background(brush = backgroundBrush)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .then(
                if (canExpand) {
                    Modifier.clickable(role = Role.Button) {
                        isExpanded = !isExpanded
                    }
                } else {
                    Modifier
                }
            )
            .padding(paddingValues = contentPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_sparkles),
                        contentDescription = null,
                        tint = startAccent,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = badgeLabel,
                        fontFamily = fontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.25.sp,
                        color = customColors.textPrimary
                    )
                }

                if (canExpand) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isExpanded) Res.string.action_show_less else Res.string.action_show_more
                            ),
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = customColors.textSecondary
                        )
                        Icon(
                            imageVector = if (isExpanded) {
                                Icons.Rounded.KeyboardArrowUp
                            } else {
                                Icons.Rounded.KeyboardArrowDown
                            },
                            contentDescription = null,
                            tint = customColors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = summary,
                fontFamily = fontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = customColors.textPrimary,
                maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLines,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { textLayoutResult ->
                    if (!isExpanded) {
                        isTruncated = textLayoutResult.hasVisualOverflow
                    }
                }
            )
        }
    }
}

private const val SampleLongSummary =
    "Ziyaretçiler özellikle odun ateşinde pişen etli ekmeğin hamur inceliğini, malzeme dengesini ve servis hızını öne çıkarıyor. " +
            "Porsiyonların doyurucu bulunduğu, tatlı seçeneklerinde ise kıvam ve porsiyon büyüklüğünün genel olarak beğenildiği belirtiliyor. " +
            "Hafta sonu akşam saatlerinde yoğunluk yaşanabildiği için erken saatlerin daha rahat bir deneyim sunduğu ifade ediliyor."

@Preview(name = "AI Summary - Light Collapsed", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun TastyAiSummaryCardLightCollapsedPreview() {
    TastyTheme(useDarkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            TastyAiSummaryCard(summary = SampleLongSummary)
        }
    }
}

@Preview(name = "AI Summary - Light Expanded", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun TastyAiSummaryCardLightExpandedPreview() {
    TastyTheme(useDarkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            TastyAiSummaryCard(
                summary = SampleLongSummary,
                initiallyExpanded = true
            )
        }
    }
}

@Preview(name = "AI Summary - Dark Collapsed", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun TastyAiSummaryCardDarkCollapsedPreview() {
    TastyTheme(useDarkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            TastyAiSummaryCard(summary = SampleLongSummary)
        }
    }
}

@Preview(name = "AI Summary - Dark Expanded", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun TastyAiSummaryCardDarkExpandedPreview() {
    TastyTheme(useDarkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            TastyAiSummaryCard(
                summary = SampleLongSummary,
                initiallyExpanded = true
            )
        }
    }
}