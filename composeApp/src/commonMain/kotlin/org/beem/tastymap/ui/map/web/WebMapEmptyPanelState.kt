package org.beem.tastymap.ui.map.web

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.TastyTheme
import org.beem.tastymap.ui.theme.getAppFontFamily
import org.jetbrains.compose.resources.stringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.web_empty_chip_bakery
import tastymap.composeapp.generated.resources.web_empty_chip_breakfast
import tastymap.composeapp.generated.resources.web_empty_chip_cafe
import tastymap.composeapp.generated.resources.web_empty_chip_dessert
import tastymap.composeapp.generated.resources.web_empty_chip_restaurant
import tastymap.composeapp.generated.resources.web_empty_features_title
import tastymap.composeapp.generated.resources.web_empty_guest_title_highlight
import tastymap.composeapp.generated.resources.web_empty_guest_title_prefix
import tastymap.composeapp.generated.resources.web_empty_quick_search_label
import tastymap.composeapp.generated.resources.web_empty_step1_desc
import tastymap.composeapp.generated.resources.web_empty_step1_title
import tastymap.composeapp.generated.resources.web_empty_step2_desc
import tastymap.composeapp.generated.resources.web_empty_step2_title
import tastymap.composeapp.generated.resources.web_empty_step3_desc
import tastymap.composeapp.generated.resources.web_empty_step3_title
import tastymap.composeapp.generated.resources.web_empty_subtitle
import tastymap.composeapp.generated.resources.web_empty_welcome_prefix

private data class QuickChipItem(
    val label: String,
    val query: String,
    val dotColor: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebMapEmptyPanelState(
    userName: String? = null,
    modifier: Modifier = Modifier,
    onQuickSearch: (String) -> Unit = {}
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val scrollState = rememberScrollState()

    val restaurantLabel = stringResource(Res.string.web_empty_chip_restaurant)
    val cafeLabel = stringResource(Res.string.web_empty_chip_cafe)
    val bakeryLabel = stringResource(Res.string.web_empty_chip_bakery)
    val dessertLabel = stringResource(Res.string.web_empty_chip_dessert)
    val breakfastLabel = stringResource(Res.string.web_empty_chip_breakfast)

    val quickChips = listOf(
        QuickChipItem(restaurantLabel, restaurantLabel, customColors.navy),
        QuickChipItem(cafeLabel, cafeLabel, customColors.accentAmber),
        QuickChipItem(bakeryLabel, bakeryLabel, customColors.gold),
        QuickChipItem(dessertLabel, dessertLabel, customColors.accentEmerald),
        QuickChipItem(breakfastLabel, breakfastLabel, customColors.gourmetOrange)
    )

    val cleanName = userName?.trim()?.takeIf { it.isNotEmpty() }
    val welcomePrefix = stringResource(Res.string.web_empty_welcome_prefix)
    val guestTitlePrefix = stringResource(Res.string.web_empty_guest_title_prefix)
    val guestTitleHighlight = stringResource(Res.string.web_empty_guest_title_highlight)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // 1. Üst Küçük Etiket
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(customColors.gourmetOrange)
            )
            Text(
                text = "TastyMap",
                fontFamily = fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = customColors.textTertiary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Kişisel Karşılama Başlığı
        Text(
            text = buildAnnotatedString {
                if (cleanName != null) {
                    append("$welcomePrefix\n")
                    withStyle(SpanStyle(color = customColors.gourmetOrange)) {
                        append(cleanName)
                    }
                } else {
                    append("$guestTitlePrefix\n")
                    withStyle(SpanStyle(color = customColors.gourmetOrange)) {
                        append(guestTitleHighlight)
                    }
                }
            },
            fontFamily = fontFamily,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = customColors.textPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(Res.string.web_empty_subtitle),
            fontFamily = fontFamily,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = customColors.textSecondary
        )

        Spacer(modifier = Modifier.height(26.dp))

        // 3. Hızlı Arama Çipleri (Harita pin renkleriyle eşleşen noktalı piller)
        Text(
            text = stringResource(Res.string.web_empty_quick_search_label),
            fontFamily = fontFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
            color = customColors.textTertiary
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickChips.forEach { chip ->
                QuickSearchPill(
                    item = chip,
                    onClick = { onQuickSearch(chip.query) }
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        HorizontalDivider(
            thickness = 0.8.dp,
            color = customColors.dividerOnVariant.copy(alpha = 0.55f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Editoryal "Neler Yapabilirsin" Akışı
        Text(
            text = stringResource(Res.string.web_empty_features_title),
            fontFamily = fontFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
            color = customColors.textTertiary
        )

        Spacer(modifier = Modifier.height(16.dp))

        EditorialStepRow(
            index = "01",
            title = stringResource(Res.string.web_empty_step1_title),
            description = stringResource(Res.string.web_empty_step1_desc)
        )

        Spacer(modifier = Modifier.height(18.dp))

        EditorialStepRow(
            index = "02",
            title = stringResource(Res.string.web_empty_step2_title),
            description = stringResource(Res.string.web_empty_step2_desc)
            )

        Spacer(modifier = Modifier.height(18.dp))

        EditorialStepRow(
            index = "03",
            title = stringResource(Res.string.web_empty_step3_title),
            description = stringResource(Res.string.web_empty_step3_desc)
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun QuickSearchPill(
    item: QuickChipItem,
    onClick: () -> Unit
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    val bg = if (customColors.isDark) {
        customColors.surfaceVariant.copy(alpha = 0.45f)
    } else {
        customColors.surface
    }
    val border = if (customColors.isDark) {
        customColors.borderStrong.copy(alpha = 0.5f)
    } else {
        customColors.borderLight
    }

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(0.9.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(item.dotColor)
            )
            Text(
                text = item.label,
                fontFamily = fontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = customColors.textPrimary
            )
        }
    }
}

@Composable
private fun EditorialStepRow(
    index: String,
    title: String,
    description: String
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = index,
            fontFamily = fontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = customColors.gourmetOrange.copy(alpha = 0.85f),
            modifier = Modifier
                .width(28.dp)
                .padding(top = 2.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = fontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = customColors.textPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                fontFamily = fontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = customColors.textBody
            )
        }
    }
}

@Composable
fun WebMapEmptyPanel(
    userName: String? = null,
    modifier: Modifier = Modifier,
    onQuickSearch: (String) -> Unit = {}
) {
    val customColors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        WebMapEmptyPanelState(
            userName = userName,
            modifier = modifier,
            onQuickSearch = onQuickSearch
        )
    }
}

@Composable
private fun PreviewPanelContainer(
    useDarkTheme: Boolean,
    content: @Composable () -> Unit
) {
    TastyTheme(useDarkTheme = useDarkTheme) {
        content()
    }
}

@Preview(name = "Web Empty Panel - Dark", widthDp = 380, heightDp = 760)
@Composable
private fun WebMapEmptyPanelStateDarkPreview() {
    PreviewPanelContainer(useDarkTheme = true) {
        val customColor = LocalCustomColors.current
        WebMapEmptyPanel(
            modifier = Modifier.background(customColor.background)
        )
    }
}

@Preview(name = "Web Empty Panel - Light", widthDp = 380, heightDp = 760)
@Composable
private fun WebMapEmptyPanelStateLightPreview() {
    PreviewPanelContainer(useDarkTheme = false) {
        val customColor = LocalCustomColors.current
        WebMapEmptyPanel(
            modifier = Modifier.background(customColor.background)
        )
    }
}