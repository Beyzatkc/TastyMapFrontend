package org.beem.tastymap.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun InteractiveCutleryRatingBar(
    score: Double,
    onScoreChange: (Double) -> Unit,
    onScoreSelected: (Double) -> Unit,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    iconSize: Dp = 36.dp,
    filledColor: Color,
    emptyColor: Color
) {
    InteractiveVectorRatingBar(
        score = score,
        imageVector = Icons.Rounded.Restaurant,
        onScoreChange = onScoreChange,
        onScoreSelected = onScoreSelected,
        modifier = modifier,
        maxRating = maxRating,
        iconSize = iconSize,
        filledColor = filledColor,
        emptyColor = emptyColor
    )
}

@Composable
fun InteractiveVectorRatingBar(
    score: Double,
    imageVector: ImageVector,
    onScoreChange: (Double) -> Unit,
    onScoreSelected: (Double) -> Unit,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    iconSize: Dp = 36.dp,
    filledColor: Color,
    emptyColor: Color
) {
    var rowWidthPx by remember { mutableFloatStateOf(1f) }
    var hoveredScore by remember { mutableStateOf<Double?>(null) }

    val latestScore by rememberUpdatedState(score)
    val latestOnScoreChange by rememberUpdatedState(onScoreChange)
    val latestOnScoreSelected by rememberUpdatedState(onScoreSelected)

    val safeScore = (hoveredScore ?: score).coerceIn(0.0, maxRating.toDouble())

    Row(
        modifier = modifier
            .fillMaxWidth()
            .pointerHoverIcon(PointerIcon.Hand)
            .onSizeChanged { size ->
                if (size.width > 0) {
                    rowWidthPx = size.width.toFloat()
                }
            }
            .pointerInput(maxRating) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        when (event.type) {
                            PointerEventType.Enter, PointerEventType.Move -> {
                                if (change != null && !change.pressed) {
                                    hoveredScore = calculateSteppedScore(
                                        xPos = change.position.x,
                                        widthPx = rowWidthPx,
                                        maxRating = maxRating
                                    )
                                }
                            }
                            PointerEventType.Exit -> {
                                hoveredScore = null
                            }
                        }
                    }
                }
            }
            .pointerInput(maxRating) {
                detectTapGestures { offset ->
                    val calculated = calculateSteppedScore(
                        xPos = offset.x,
                        widthPx = rowWidthPx,
                        maxRating = maxRating
                    )
                    hoveredScore = null
                    latestOnScoreChange(calculated)
                    latestOnScoreSelected(calculated)
                }
            }
            .pointerInput(maxRating) {
                detectDragGestures(
                    onDragStart = { offset ->
                        hoveredScore = null
                        val calculated = calculateSteppedScore(
                            xPos = offset.x,
                            widthPx = rowWidthPx,
                            maxRating = maxRating
                        )
                        latestOnScoreChange(calculated)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val calculated = calculateSteppedScore(
                            xPos = change.position.x,
                            widthPx = rowWidthPx,
                            maxRating = maxRating
                        )
                        latestOnScoreChange(calculated)
                    },
                    onDragEnd = {
                        latestOnScoreSelected(latestScore)
                    },
                    onDragCancel = {
                        latestOnScoreSelected(latestScore)
                    }
                )
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until maxRating) {
            val fillFraction = (safeScore - index).coerceIn(0.0, 1.0).toFloat()
            PartialVectorIcon(
                imageVector = imageVector,
                fillFraction = fillFraction,
                size = iconSize,
                filledColor = filledColor,
                emptyColor = emptyColor
            )
        }
    }
}

private fun calculateSteppedScore(
    xPos: Float,
    widthPx: Float,
    maxRating: Int
): Double {
    if (widthPx <= 0f) return 0.5
    val fraction = (xPos / widthPx).coerceIn(0f, 1f)
    val stepped = ((fraction * maxRating.toDouble()) * 2.0).roundToInt() / 2.0
    return stepped.coerceIn(0.5, maxRating.toDouble())
}