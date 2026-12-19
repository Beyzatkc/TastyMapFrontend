package org.beem.tastymap.core.util

@JsFun("() => { const d = new Date(); return d.getDay() === 0 ? 7 : d.getDay(); }")
private external fun jsGetIsoDayOfWeek(): Int

@JsFun("() => new Date().getHours()")
private external fun jsGetHours(): Int

@JsFun("() => new Date().getMinutes()")
private external fun jsGetMinutes(): Int

actual fun getCurrentLocalTime(): SimpleLocalTime = SimpleLocalTime(
    dayOfWeekIso = jsGetIsoDayOfWeek(),
    hour = jsGetHours(),
    minute = jsGetMinutes()
)


@JsFun("(ms) => new Date(ms).getFullYear()")
private external fun jsGetYear(ms: Double): Int

@JsFun("(ms) => new Date(ms).getMonth() + 1")
private external fun jsGetMonth(ms: Double): Int

@JsFun("(ms) => new Date(ms).getDate()")
private external fun jsGetDayOfMonth(ms: Double): Int

actual fun epochMillisToLocalDate(epochMillis: Long): SimpleLocalDate {
    val ms = epochMillis.toDouble()
    return SimpleLocalDate(
        year = jsGetYear(ms),
        month = jsGetMonth(ms),
        day = jsGetDayOfMonth(ms)
    )
}