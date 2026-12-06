package org.beem.tastymap.core.util

expect class ShareManager {
    fun shareText(text: String, title: String? = null)
}