package org.beem.tastymap.core.util

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.toClipEntry

actual fun String.toPlainTextClipEntry(): ClipEntry {
    return ClipData.newPlainText("", this).toClipEntry()
}