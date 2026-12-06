package org.beem.tastymap.core.util

import kotlin.math.abs
import kotlin.math.round

fun Int.formatInteger(
    separator: Char = '.'
): String {
    val isNegative = this < 0
    val digits = abs(this.toLong()).toString()
    val formatted = digits
        .reversed()
        .chunked(3)
        .joinToString(separator.toString())
        .reversed()
    return if (isNegative) "-$formatted" else formatted
}

fun Double.formatOneDecimal(
    decimalSeparator: Char = '.'
): String {
    val roundedTenths = round(this * 10.0).toLong()
    val isNegative = roundedTenths < 0
    val absTenths = abs(roundedTenths)
    val whole = absTenths / 10
    val fraction = absTenths % 10
    val sign = if (isNegative) "-" else ""
    return "$sign$whole$decimalSeparator$fraction"
}