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
