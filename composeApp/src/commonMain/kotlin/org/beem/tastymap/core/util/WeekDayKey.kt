package org.beem.tastymap.core.util

import org.jetbrains.compose.resources.StringResource
import tastymap.composeapp.generated.resources.Res
import tastymap.composeapp.generated.resources.day_friday
import tastymap.composeapp.generated.resources.day_monday
import tastymap.composeapp.generated.resources.day_saturday
import tastymap.composeapp.generated.resources.day_sunday
import tastymap.composeapp.generated.resources.day_thursday
import tastymap.composeapp.generated.resources.day_tuesday
import tastymap.composeapp.generated.resources.day_wednesday

enum class WeekdayKey(val stringRes: StringResource) {
    MONDAY(Res.string.day_monday),
    TUESDAY(Res.string.day_tuesday),
    WEDNESDAY(Res.string.day_wednesday),
    THURSDAY(Res.string.day_thursday),
    FRIDAY(Res.string.day_friday),
    SATURDAY(Res.string.day_saturday),
    SUNDAY(Res.string.day_sunday);

    companion object {
        fun fromRawDay(raw: String): WeekdayKey? {
            val normalized = raw.trim().lowercase()
            return when {
                normalized.startsWith("pazartesi") || normalized == "monday" -> MONDAY
                normalized.startsWith("salı") || normalized.startsWith("sali") || normalized == "tuesday" -> TUESDAY
                normalized.startsWith("çarşamba") || normalized.startsWith("carsamba") || normalized == "wednesday" -> WEDNESDAY
                normalized.startsWith("perşembe") || normalized.startsWith("persembe") || normalized == "thursday" -> THURSDAY
                normalized.startsWith("cuma") && !normalized.startsWith("cumartesi") || normalized == "friday" -> FRIDAY
                normalized.startsWith("cumartesi") || normalized == "saturday" -> SATURDAY
                normalized.startsWith("pazar") && !normalized.startsWith("pazartesi") || normalized == "sunday" -> SUNDAY
                else -> null
            }
        }
    }
}