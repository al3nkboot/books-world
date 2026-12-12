package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.ReadingSession
import kotlin.math.ceil

/** An honest, approximate finish estimate for a book in progress. */
data class PaceEstimate(
    val daysRemaining: Int,
    val finishEpochDay: Long,
)

/**
 * Estimates when a book will be finished from the reading pace of the last
 * [WINDOW_DAYS] calendar days. Calendar days (not reading days) are used so
 * rest days count against the pace, which is what a finish date must reflect.
 *
 * Returns null rather than a made-up number when there is too little data:
 * fewer than [MIN_SESSIONS] sessions inside the window, or nothing left.
 */
object PaceCalculator {

    const val WINDOW_DAYS = 28
    const val MIN_SESSIONS = 3

    fun estimate(
        sessions: List<ReadingSession>,
        remainingPages: Int,
        todayEpochDay: Long,
    ): PaceEstimate? {
        if (remainingPages <= 0) return null
        val windowStart = todayEpochDay - (WINDOW_DAYS - 1)
        val recent = sessions.filter { it.readOn in windowStart..todayEpochDay }
        if (recent.size < MIN_SESSIONS) return null
        val pagesInWindow = recent.sumOf { it.pagesRead.coerceAtLeast(0) }
        if (pagesInWindow <= 0) return null
        val pagesPerDay = pagesInWindow.toDouble() / WINDOW_DAYS
        val daysRemaining = ceil(remainingPages / pagesPerDay).toInt().coerceAtLeast(1)
        return PaceEstimate(
            daysRemaining = daysRemaining,
            finishEpochDay = todayEpochDay + daysRemaining,
        )
    }
}
