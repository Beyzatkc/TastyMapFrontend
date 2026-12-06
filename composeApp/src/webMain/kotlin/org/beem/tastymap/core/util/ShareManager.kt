package org.beem.tastymap.core.util

import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.link_copied_to_clipboard

actual class ShareManager {
    actual fun shareText(text: String, title: String?) {
        window.navigator.clipboard.writeText(text)
        MainScope().launch {
            ToastManager.show(getString(Res.string.link_copied_to_clipboard))
        }
    }
}