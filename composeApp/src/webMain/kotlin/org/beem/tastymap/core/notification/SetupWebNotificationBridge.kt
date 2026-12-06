package org.beem.tastymap.core.notification

import kotlinx.browser.window
import org.beem.tastymap.core.navigation.DeepLinkManager
import org.beem.tastymap.ui.common.NotificationBadgeManager
import org.w3c.dom.CustomEvent

@OptIn(ExperimentalWasmJsInterop::class)
fun setupWebNotificationBridge(badgeManager: NotificationBadgeManager) {
    window.addEventListener("onNotificationReceived", {
        badgeManager.updateBadge(true)
    })

    window.addEventListener("onNotificationClick", { event ->
        val url = (event as? CustomEvent)?.detail?.toString()
        if (!url.isNullOrBlank()) {
            DeepLinkManager.handleLink(url)
        }
    })
}