package org.beem.tastymap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.beem.tastymap.core.util.log.AppLogger
import org.beem.tastymap.ui.theme.LocalCustomColors
import org.beem.tastymap.ui.theme.getAppFontFamily


/*
@Composable
fun TastyUserAvatar(
    name: String,
    imageUrl: String? = null,
    size: Dp = 36.dp,
    containerColor: Color = LocalCustomColors.current.surfaceVariant,
    contentColor: Color = LocalCustomColors.current.textSecondary,
    modifier: Modifier = Modifier
) {
    val fontFamily = getAppFontFamily()

    val initials = remember(name) {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "TM"
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        // Fallback olarak altta durur; resim yoksa veya yüklenemezse görünür
        Text(
            text = initials,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp,
            color = contentColor,
            maxLines = 1
        )

        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Medium
            )
        }
    }
}

*/


@Composable
fun TastyUserAvatar(
    name: String,
    imageUrl: String? = null,
    size: Dp = 36.dp,
    containerColor: Color = LocalCustomColors.current.surfaceVariant,
    contentColor: Color = LocalCustomColors.current.textSecondary,
    modifier: Modifier = Modifier
) {
    val fontFamily = getAppFontFamily()

    LaunchedEffect(name, imageUrl) {
        AppLogger.d("TastyUserAvatar", "Render -> name='$name', imageUrl='$imageUrl'")
    }

    val initials = remember(name) {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "TM"
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp,
            color = contentColor,
            maxLines = 1
        )

        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Medium,
                onLoading = {
                    AppLogger.d("TastyUserAvatar", "Loading -> $imageUrl")
                },
                onSuccess = { success ->
                    AppLogger.d(
                        "TastyUserAvatar",
                        "Success -> $imageUrl (source=${success.result.dataSource})"
                    )
                },
                onError = { error ->
                    val throwable = error.result.throwable
                    AppLogger.e(
                        "TastyUserAvatar",
                        "Error -> $imageUrl | ${throwable::class.simpleName}: ${throwable.message}",
                        throwable
                    )
                }
            )
        }
    }
}