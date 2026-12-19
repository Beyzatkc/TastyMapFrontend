package org.beem.tastymap.ui.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.beem.tastymap.place.model.review.ReviewItem
import org.beem.tastymap.place.model.review.UserReviewSummaryDto
import org.beem.tastymap.ui.theme.LocalCustomColors

@Composable
fun WebAddReviewDialog(
    placeId: String,
    restaurantName: String,
    initialMainScore: Double = 0.0,
    existingReview: UserReviewSummaryDto? = null,
    onDismiss: () -> Unit,
    onReviewSubmittedSuccessfully: (ReviewItem, UserReviewSummaryDto) -> Unit,
    onReviewUpdatedSuccessfully: (ReviewItem, UserReviewSummaryDto) -> Unit,
    onReviewDeletedSuccessfully: (Long, Double) -> Unit
) {
    val customColors = LocalCustomColors.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(20.dp),
            color = customColors.surface,
            border = BorderStroke(1.dp, customColors.borderLight),
            shadowElevation = 12.dp
        ) {
            AddReviewFormContent(
                placeId = placeId,
                restaurantName = restaurantName,
                initialMainScore = initialMainScore,
                existingReview = existingReview,
                showCloseButton = true,
                onDismiss = onDismiss,
                onReviewSubmittedSuccessfully = onReviewSubmittedSuccessfully,
                onReviewUpdatedSuccessfully = onReviewUpdatedSuccessfully,
                onReviewDeletedSuccessfully = onReviewDeletedSuccessfully,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}