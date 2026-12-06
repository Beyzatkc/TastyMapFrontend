package org.beem.tastymap.ui.detailsheet.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.beem.tastymap.data.model.Restaurant
import org.beem.tastymap.place.state.PlaceDetailsUiState
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily

@Composable
fun PeekHeaderSection(
    restaurant: Restaurant,
    detailsUiState: PlaceDetailsUiState,
    isSaved: Boolean = false,
    onCloseClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit = {}
) {
    val customColors = LocalCustomColors.current
    val fontFamily = getAppFontFamily()
    val details = detailsUiState.details

    val displayName = details?.name ?: restaurant.name
    val tastyRating = details?.tastyMapRating
    val googleRating = details?.googleRating ?: restaurant.rating
    val primaryCategory = details?.types?.firstOrNull { it != "point_of_interest" && it != "establishment" }
        ?.replace("_", " ")
        ?.replaceFirstChar { it.uppercase() }
        ?: restaurant.category.replaceFirstChar { it.uppercase() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Üst Satır: Mekan İsmi + Kapat Butonu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    fontFamily = fontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    color = customColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (primaryCategory.isNotBlank()) {
                        Text(
                            text = primaryCategory,
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = customColors.textSecondary
                        )
                        Text(text = "•", color = customColors.textTertiary, fontSize = 11.sp)
                    }

                    if (tastyRating != null && tastyRating > 0.0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = customColors.accentAmber, modifier = Modifier.size(12.dp))
                            Text(text = "$tastyRating", fontFamily = fontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = customColors.gourmetOrange)
                        }
                    }

                    if (googleRating != null && googleRating > 0.0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = customColors.accentAmber, modifier = Modifier.size(12.dp))
                            Text(text = "$googleRating", fontFamily = fontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = customColors.textPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                onClick = onCloseClick,
                shape = CircleShape,
                color = customColors.surfaceVariant,
                modifier = Modifier
                    .size(28.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = customColors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Alt Satır: Hızlı Aksiyon Hapları
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onDirectionsClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = customColors.gourmetOrange),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(34.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(Icons.Rounded.Directions, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(text = "Yol Tarifi", fontFamily = fontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            OutlinedButton(
                onClick = onSaveClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, customColors.borderLight),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(34.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = if (isSaved) customColors.gourmetOrange else customColors.textPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isSaved) "Kaydedildi" else "Kaydet",
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = customColors.textPrimary
                )
            }

            OutlinedButton(
                onClick = onShareClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, customColors.borderLight),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(34.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, tint = customColors.textPrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Paylaş", fontFamily = fontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = customColors.textPrimary)
            }
        }
    }
}