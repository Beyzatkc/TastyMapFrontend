package org.beem.tastymap.core.util.log

object AppLogger {
    var isEnabled: Boolean = true
    private const val DEFAULT_TAG = "TastyMap"

    fun d(tag: String = DEFAULT_TAG, message: String) {
        if (isEnabled) platformLog(LogLevel.DEBUG, tag, message, null)
    }

    fun i(tag: String = DEFAULT_TAG, message: String) {
        if (isEnabled) platformLog(LogLevel.INFO, tag, message, null)
    }

    fun w(tag: String = DEFAULT_TAG, message: String, throwable: Throwable? = null) {
        if (isEnabled) platformLog(LogLevel.WARN, tag, message, throwable)
    }

    fun e(tag: String = DEFAULT_TAG, message: String, throwable: Throwable? = null) {
        if (isEnabled) platformLog(LogLevel.ERROR, tag, message, throwable)
    }
}