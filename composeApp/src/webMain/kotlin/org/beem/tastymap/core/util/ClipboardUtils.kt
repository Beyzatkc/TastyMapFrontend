package org.beem.tastymap.core.util

import androidx.compose.ui.platform.ClipEntry

actual fun String.toPlainTextClipEntry(): ClipEntry {
    return ClipEntry.withPlainText(this)
}