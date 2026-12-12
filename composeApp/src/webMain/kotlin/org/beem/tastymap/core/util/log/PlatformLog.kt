package org.beem.tastymap.core.util.log

private fun consoleDebug(message: String): Unit = js("console.debug(message)")
private fun consoleInfo(message: String): Unit = js("console.info(message)")
private fun consoleWarn(message: String): Unit = js("console.warn(message)")
private fun consoleError(message: String): Unit = js("console.error(message)")

internal actual fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?
) {
    val fullMessage = buildString {
        append("[$tag] $message")
        if (throwable != null) {
            append("\n")
            append(throwable.stackTraceToString())
        }
    }

    when (level) {
        LogLevel.DEBUG -> consoleDebug(fullMessage)
        LogLevel.INFO -> consoleInfo(fullMessage)
        LogLevel.WARN -> consoleWarn(fullMessage)
        LogLevel.ERROR -> consoleError(fullMessage)
    }
}