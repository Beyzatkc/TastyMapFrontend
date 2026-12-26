package org.beem.tastymap.ui.detailsheet.model

import androidx.compose.ui.graphics.vector.ImageVector

data class AboutRowItem(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val copyable: Boolean
)