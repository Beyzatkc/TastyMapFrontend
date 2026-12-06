package org.beem.tastymap.ui.review.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.beem.tastymap.ui.theme.LocalCustomColors

@Composable
fun TastyPinItem(
    fillFraction: Float,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = LocalCustomColors.current.isDark
) {
    val customColors = LocalCustomColors.current
    val animatedScale by animateFloatAsState(
        targetValue = if (fillFraction > 0f) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label = "pinScale"
    )

    val pinVector = rememberTastyPinIcon(
        isDarkTheme = isDarkTheme,
        innerPlateColor = if (isDarkTheme) customColors.surface else Color.White
    )

    val emptyPinTint = if (isDarkTheme) {
        customColors.borderStrong.copy(alpha = 0.35f)
    } else {
        customColors.borderStrong.copy(alpha = 0.18f)
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .scale(animatedScale),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = pinVector,
            contentDescription = null,
            tint = emptyPinTint,
            modifier = Modifier
                .fillMaxSize()
        )

        if (fillFraction > 0f) {
            Icon(
                imageVector = pinVector,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .drawWithContent {
                        clipRect(
                            left = 0f,
                            top = 0f,
                            right = size.width * fillFraction,
                            bottom = size.height
                        ) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )
        }
    }
}

@Preview
@Composable
fun preview() {
    TastyPinItem(
        fillFraction = 5f,
        isDarkTheme = true
    )
}