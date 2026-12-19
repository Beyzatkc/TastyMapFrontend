package org.beem.tastymap.core.util

import java.util.Calendar

actual fun getCurrentLocalTime(): SimpleLocalTime {
    val cal = Calendar.getInstance()
    val isoDay = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }
    return SimpleLocalTime(
        dayOfWeekIso = isoDay,
        hour = cal.get(Calendar.HOUR_OF_DAY),
        minute = cal.get(Calendar.MINUTE)
    )
}

actual fun epochMillisToLocalDate(epochMillis: Long): SimpleLocalDate {
    val cal = Calendar.getInstance().apply {
        timeInMillis = epochMillis
    }
    return SimpleLocalDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}