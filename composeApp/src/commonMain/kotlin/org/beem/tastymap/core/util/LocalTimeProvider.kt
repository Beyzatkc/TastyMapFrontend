package org.beem.tastymap.core.util

data class SimpleLocalTime(
    val dayOfWeekIso: Int,
    val hour: Int,
    val minute: Int
)

expect fun getCurrentLocalTime(): SimpleLocalTime


data class SimpleLocalDate(
    val year: Int,
    val month: Int,
    val day: Int
)

expect fun epochMillisToLocalDate(epochMillis: Long): SimpleLocalDate