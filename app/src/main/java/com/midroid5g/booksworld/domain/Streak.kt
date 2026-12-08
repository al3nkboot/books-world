package com.midroid5g.booksworld.domain

import java.time.LocalDate

enum class DayState { GOAL_MET, PARTIAL, EMPTY, REST, FUTURE }

data class StreakStats(
    val current: Int = 0,
    val restUsedThisMonth: Int = 0,
    val restRemaining: Int = 0,
    val restDays: Set<LocalDate> = emptySet(),
)

/**
 * Pure streak and rest-day arithmetic. Everything is derived from the recorded sessions so a day
 * completed later frees the rest day it had consumed.
 */
object StreakCalculator {

    fun compute(
        today: LocalDate,
        pagesByDay: Map<LocalDate, Int>,
        targetPages: Int,
        restDaysPerMonth: Int,
        calendar: CalendarType,
    ): StreakStats {
        // The map order is not guaranteed (sessions arrive ordered by readOn DESC), so derive the
        // earliest reading day explicitly instead of trusting the first entry.
        val firstRead = pagesByDay.filterValues { it > 0 }.keys.minOrNull()
            ?: pagesByDay.keys.minOrNull()
            ?: return StreakStats(restRemaining = restDaysPerMonth.coerceAtLeast(0))

        val target = targetPages.coerceAtLeast(1)
        var day = if ((pagesByDay[today] ?: 0) >= target) today else today.minusDays(1)

        var streak = 0
        val used = mutableSetOf<LocalDate>()
        val usedPerMonth = mutableMapOf<CalendarMonth, Int>()

        while (!day.isBefore(firstRead)) {
            val pages = pagesByDay[day] ?: 0
            if (pages >= target) {
                streak++
            } else {
                val month = Calendars.of(day, calendar)
                val spent = usedPerMonth[month] ?: 0
                if (restDaysPerMonth > 0 && spent < restDaysPerMonth) {
                    usedPerMonth[month] = spent + 1
                    used += day
                    streak++
                } else {
                    break
                }
            }
            day = day.minusDays(1)
        }

        val thisMonth = Calendars.of(today, calendar)
        val usedThisMonth = usedPerMonth[thisMonth] ?: 0
        return StreakStats(
            current = streak,
            restUsedThisMonth = usedThisMonth,
            restRemaining = (restDaysPerMonth - usedThisMonth).coerceAtLeast(0),
            restDays = used,
        )
    }

    fun stateOf(
        date: LocalDate,
        today: LocalDate,
        pagesByDay: Map<LocalDate, Int>,
        targetPages: Int,
        restDays: Set<LocalDate>,
    ): DayState {
        if (date.isAfter(today)) return DayState.FUTURE
        if (date in restDays) return DayState.REST
        val pages = pagesByDay[date] ?: 0
        val target = targetPages.coerceAtLeast(1)
        return when {
            pages >= target -> DayState.GOAL_MET
            pages > 0 -> DayState.PARTIAL
            else -> DayState.EMPTY
        }
    }
}
