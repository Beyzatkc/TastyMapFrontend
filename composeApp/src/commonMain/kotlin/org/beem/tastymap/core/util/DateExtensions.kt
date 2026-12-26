package org.beem.tastymap.core.util


fun Long.toFormatTimestamp(): String {
    if (this <= 0L) return ""

    val epochMillis = if (this < 100_000_000_000L) this * 1000L else this
    val date = epochMillisToLocalDate(epochMillis)

    val day = date.day.toString().padStart(2, '0')
    val month = date.month.toString().padStart(2, '0')

    return "$day.$month.${date.year}"
}