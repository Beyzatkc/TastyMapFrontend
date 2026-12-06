package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.ui.detailsheet.model.DetailTabType
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily

@Composable
fun TastyDetailTabBar(
    selectedTab: DetailTabType,
    onTabSelected: (DetailTabType) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<DetailTabType> = DetailTabType.entries,
    contentHorizontalPadding: Dp = 20.dp,
    selectedColor: Color = LocalCustomColors.current.gourmetOrange,
    unselectedColor: Color = LocalCustomColors.current.textSecondary,
    dividerColor: Color = LocalCustomColors.current.borderLight
) {
    val fontFamily = getAppFontFamily()
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    // Her tab'ın (xOffsetPx, widthPx) bilgisini tutar
    val tabBounds = remember { mutableStateMapOf<DetailTabType, Pair<Float, Float>>() }
    val selectedBounds = tabBounds[selectedTab]

    val indicatorOffset by animateDpAsState(
        targetValue = with(density) { (selectedBounds?.first ?: 0f).toDp() },
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
    )
    val indicatorWidth by animateDpAsState(
        targetValue = with(density) { (selectedBounds?.second ?: 0f).toDp() },
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
        ) {
            Box(modifier = Modifier.padding(horizontal = contentHorizontalPadding)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == selectedTab
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) selectedColor else unselectedColor,
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                        )

                        Box(
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    tabBounds[tab] = coords.positionInParent().x to coords.size.width.toFloat()
                                }
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onTabSelected(tab) }
                                .padding(top = 10.dp, bottom = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.title(),
                                fontFamily = fontFamily,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }

                // Divider'ın hemen üstünde kayan gösterge çizgisi
                if (selectedBounds != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = indicatorOffset)
                            .width(indicatorWidth)
                            .height(3.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(selectedColor)
                    )
                }
            }
        }

        HorizontalDivider(
            color = dividerColor,
            thickness = 1.dp
        )
    }
}