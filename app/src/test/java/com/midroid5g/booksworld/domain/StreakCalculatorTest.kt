package com.midroid5g.booksworld.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val target = 20

    private fun compute(
        today: String,
        pages: Map<String, Int>,
        restDays: Int = 4,
        calendar: CalendarType = CalendarType.GREGORIAN,
    ): StreakStats = StreakCalculator.compute(
        today = LocalDate.parse(today),
        pagesByDay = pages.mapKeys { LocalDate.parse(it.key) },
        targetPages = target,
        restDaysPerMonth = restDays,
        calendar = calendar,
    )

    /**
     * Builds [count] consecutive goal days ending at [end], keeping insertion order either
     * descending (newest first, like the DB) or ascending.
     */
    private fun streakDays(
        end: String,
        count: Int,
        descending: Boolean,
    ): Map<String, Int> {
        val last = LocalDate.parse(end)
        val dates = (0 until count).map { last.minusDays(it.toLong()) }
        val ordered = if (descending) dates else dates.reversed()
        return ordered.associateTo(linkedMapOf()) { it.toString() to 20 }
    }

    @Test
    fun consecutiveGoalDaysFormAStreak() {
        val stats = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-05" to 20, "2026-12-06" to 25, "2026-12-07" to 20),
        )
        assertEquals(3, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(4, stats.restRemaining)
    }

    @Test
    fun runningDayWithoutGoalDoesNotBreakTheStreak() {
        val stats = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-05" to 20, "2026-12-06" to 20, "2026-12-07" to 5),
        )
        assertEquals(2, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
    }

    @Test
    fun restDayBridgesAGap() {
        val stats = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-05" to 20, "2026-12-07" to 20),
            restDays = 2,
        )
        assertEquals(3, stats.current)
        assertEquals(1, stats.restUsedThisMonth)
        assertEquals(1, stats.restRemaining)
    }

    @Test
    fun exhaustedRestEndsTheStreak() {
        val stats = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-03" to 20, "2026-12-06" to 20, "2026-12-07" to 20),
            restDays = 1,
        )
        // 7 and 6 are met, 5 is an empty day that spends the only rest day,
        // 4 is empty with no budget left, so 3 is out of reach.
        assertEquals(3, stats.current)
        assertEquals(1, stats.restUsedThisMonth)
        assertEquals(0, stats.restRemaining)
    }

    @Test
    fun restBudgetDoesNotCarryBetweenMonths() {
        val stats = compute(
            today = "2026-12-07",
            pages = mapOf(
                "2026-12-01" to 20,
                "2026-12-02" to 20,
                "2026-12-04" to 20,
                "2026-12-06" to 20,
                "2026-12-07" to 20,
            ),
            restDays = 1,
        )
        assertEquals(4, stats.current)
        assertEquals(1, stats.restUsedThisMonth)
        assertEquals(0, stats.restRemaining)
    }

    @Test
    fun hijriAndGregorianMonthsSpendRestSeparately() {
        // A Hijri month start that is not the first day of a Gregorian month.
        var today = LocalDate.of(2026, 3, 1)
        while (true) {
            val start = Calendars.start(Calendars.of(today, CalendarType.HIJRI), CalendarType.HIJRI)
            if (!start.isBefore(LocalDate.of(2026, 3, 1)) && start.dayOfMonth >= 3) {
                today = start
                break
            }
            today = today.plusDays(1)
        }
        val pages = mapOf(
            today.minusDays(2).toString() to 20,
            today.toString() to 20,
        )

        val hijri = StreakCalculator.compute(today, pages.mapKeys { LocalDate.parse(it.key) }, target, 1, CalendarType.HIJRI)
        val gregorian = StreakCalculator.compute(today, pages.mapKeys { LocalDate.parse(it.key) }, target, 1, CalendarType.GREGORIAN)

        assertEquals(3, hijri.current)
        assertEquals(0, hijri.restUsedThisMonth)
        assertEquals(1, hijri.restRemaining)

        assertEquals(3, gregorian.current)
        assertEquals(1, gregorian.restUsedThisMonth)
        assertEquals(0, gregorian.restRemaining)
    }

    @Test
    fun completingAGapLaterFreesItsRestDay() {
        val before = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-05" to 20, "2026-12-07" to 20),
            restDays = 4,
        )
        assertEquals(1, before.restUsedThisMonth)
        assertEquals(3, before.current)

        val after = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-05" to 20, "2026-12-06" to 20, "2026-12-07" to 20),
            restDays = 4,
        )
        assertEquals(0, after.restUsedThisMonth)
        assertEquals(3, after.current)
    }

    @Test
    fun noRestIsSpentBeforeTheFirstReadingDay() {
        val stats = compute(
            today = "2026-12-07",
            pages = mapOf("2026-12-07" to 20),
            restDays = 4,
        )
        assertEquals(1, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(4, stats.restRemaining)
    }

    @Test
    fun descendingThirtySevenDayStreakCountsEveryDay() {
        // Sessions arrive newest-first from the DB, so the map is in descending order.
        val stats = compute(
            today = "2026-12-07",
            pages = streakDays(end = "2026-12-07", count = 37, descending = true),
        )
        assertEquals(37, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(4, stats.restRemaining)
    }

    @Test
    fun ascendingThirtySevenDayStreakCountsEveryDay() {
        val stats = compute(
            today = "2026-12-07",
            pages = streakDays(end = "2026-12-07", count = 37, descending = false),
        )
        assertEquals(37, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(4, stats.restRemaining)
    }

    @Test
    fun gapBreaksADescendingStreakWhenThereIsNoRestBudget() {
        val pages = linkedMapOf(
            "2026-12-07" to 20,
            "2026-12-06" to 20,
            "2026-12-05" to 20,
            "2026-12-04" to 0,
            "2026-12-03" to 20,
            "2026-12-02" to 20,
        )
        val stats = compute(today = "2026-12-07", pages = pages, restDays = 0)
        assertEquals(3, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(0, stats.restRemaining)
    }

    @Test
    fun todayNotYetReadKeepsADescendingStreakFromYesterday() {
        val stats = compute(
            today = "2026-12-07",
            pages = streakDays(end = "2026-12-06", count = 10, descending = true),
        )
        assertEquals(10, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(4, stats.restRemaining)
    }

    @Test
    fun emptyDataGivesNoStreakAndFullBudget() {
        val stats = compute(today = "2026-12-07", pages = emptyMap(), restDays = 3)
        assertEquals(0, stats.current)
        assertEquals(0, stats.restUsedThisMonth)
        assertEquals(3, stats.restRemaining)
    }

    @Test
    fun monthBoundariesFollowTheChosenCalendar() {
        val today = LocalDate.of(2026, 12, 7)
        val gregorianMonth = Calendars.of(today, CalendarType.GREGORIAN)
        assertEquals(12, gregorianMonth.month)
        assertEquals(LocalDate.of(2026, 12, 1), Calendars.start(gregorianMonth, CalendarType.GREGORIAN))

        val hijriMonth = Calendars.of(today, CalendarType.HIJRI)
        val hijriStart = Calendars.start(hijriMonth, CalendarType.HIJRI)
        assertEquals(hijriMonth, Calendars.of(hijriStart, CalendarType.HIJRI))
        assertEquals(1, Calendars.dayOfMonth(hijriStart, CalendarType.HIJRI))
        assertEquals(Calendars.length(hijriMonth, CalendarType.HIJRI), Calendars.dates(hijriMonth, CalendarType.HIJRI).size)
    }
}
