package com.midroid5g.booksworld.domain

import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale
import java.time.format.DecimalStyle

/** A month in either the Gregorian or the Hijri calendar. [month] is 1-based. */
data class CalendarMonth(val year: Int, val month: Int)

object Calendars {

    fun of(date: LocalDate, type: CalendarType): CalendarMonth = when (type) {
        CalendarType.GREGORIAN -> CalendarMonth(date.year, date.monthValue)
        CalendarType.HIJRI -> HijrahDate.from(date).let { hijri(it) }
    }

    fun start(month: CalendarMonth, type: CalendarType): LocalDate = when (type) {
        CalendarType.GREGORIAN -> LocalDate.of(month.year, month.month, 1)
        CalendarType.HIJRI -> LocalDate.from(HijrahDate.of(month.year, month.month, 1))
    }

    fun length(month: CalendarMonth, type: CalendarType): Int = when (type) {
        CalendarType.GREGORIAN -> start(month, type).lengthOfMonth()
        CalendarType.HIJRI -> HijrahDate.of(month.year, month.month, 1).lengthOfMonth()
    }

    fun plusMonths(month: CalendarMonth, delta: Int, type: CalendarType): CalendarMonth =
        when (type) {
            CalendarType.GREGORIAN -> CalendarMonth(month.year, month.month).let {
                val ym = java.time.YearMonth.of(it.year, it.month).plusMonths(delta.toLong())
                CalendarMonth(ym.year, ym.monthValue)
            }
            CalendarType.HIJRI -> HijrahDate.of(month.year, month.month, 1)
                .plus(delta.toLong(), java.time.temporal.ChronoUnit.MONTHS)
                .let { hijri(it) }
        }

    fun dates(month: CalendarMonth, type: CalendarType): List<LocalDate> {
        val first = start(month, type)
        return (0 until length(month, type)).map { first.plusDays(it.toLong()) }
    }

    fun title(month: CalendarMonth, type: CalendarType, locale: Locale): String {
        val pattern = DateTimeFormatter.ofPattern("LLLL yyyy", locale)
        val formatter = when (type) {
            CalendarType.GREGORIAN -> pattern
            CalendarType.HIJRI -> pattern.withChronology(HijrahChronology.INSTANCE)
        }
        return formatter.withDecimalStyle(DecimalStyle.of(locale)).format(start(month, type))
    }

    fun monthLength(date: LocalDate, type: CalendarType): Int = length(of(date, type), type)

    fun dayOfMonth(date: LocalDate, type: CalendarType): Int = when (type) {
        CalendarType.GREGORIAN -> date.dayOfMonth
        CalendarType.HIJRI -> HijrahDate.from(date).get(ChronoField.DAY_OF_MONTH)
    }

    private fun hijri(date: HijrahDate) = CalendarMonth(
        date.get(ChronoField.YEAR),
        date.get(ChronoField.MONTH_OF_YEAR),
    )
}
