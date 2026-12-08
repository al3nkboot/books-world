package com.midroid5g.booksworld.ui.components

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatDay(epochDay: Long, locale: Locale = Locale.getDefault()): String =
    DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
        .withLocale(locale)
        .withDecimalStyle(java.time.format.DecimalStyle.of(locale))
        .format(LocalDate.ofEpochDay(epochDay))

fun formatNumber(value: Int, locale: Locale = Locale.getDefault()): String =
    NumberFormat.getIntegerInstance(locale).format(value)

/** Renders ASCII digits with the digits of the given locale, for display only. */
fun localizeDigits(text: String, locale: Locale = Locale.getDefault()): String {
    val zero = java.text.DecimalFormatSymbols.getInstance(locale).zeroDigit
    return text.map { if (it in '0'..'9') zero + (it - '0') else it }.joinToString("")
}

/** Accepts digits typed in any script and returns plain ASCII digits, for parsing. */
fun normalizeDigits(text: String): String = text.map {
    when (it) {
        in '\u0660'..'\u0669' -> '0' + (it - '\u0660')
        in '\u06F0'..'\u06F9' -> '0' + (it - '\u06F0')
        else -> it
    }
}.joinToString("")
