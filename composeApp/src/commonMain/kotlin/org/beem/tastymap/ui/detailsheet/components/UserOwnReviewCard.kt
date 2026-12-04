package org.beem.tastymap.ui.detailsheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.place.model.review.UserReviewSummaryDto
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily

@Composable
fun UserOwnReviewCard(
    review: UserReviewSummaryDto,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = customColors.surfaceVariant.copy(alpha = 0.65f)
        ),
        border = BorderStroke(1.dp, customColors.borderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Senin Değerlendirmen",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = customColors.textPrimary
                    )

                    Surface(
                        color = customColors.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, customColors.borderLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = customColors.accentAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${review.rating}",
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = customColors.textPrimary
                            )
                        }
                    }
                }

                Surface(
                    onClick = onEditClick,
                    shape = CircleShape,
                    color = customColors.surface,
                    border = BorderStroke(1.dp, customColors.borderLight),
                    modifier = Modifier
                        .size(32.dp)
                        .pointerHoverIcon(PointerIcon.Hand)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Düzenle",
                            tint = customColors.textPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            review.text?.takeIf { it.isNotBlank() }?.let { reviewText ->
                Text(
                    text = reviewText,
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    color = customColors.textSecondary,
                    lineHeight = 19.sp
                )
            }
        }
    }
}