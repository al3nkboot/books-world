package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.ReadingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaceCalculatorTest {

    private val today = 20_700L

    private fun session(daysAgo: Long, pages: Int, id: Long = daysAgo) = ReadingSession(
        id = id,
        bookId = 1,
        pagesRead = pages,
        readOn = today - daysAgo,
        createdAt = 0,
    )

    @Test
    fun steadyPaceProjectsFinishDate() {
        // 280 pages in the 28-day window = 10 pages/day; 100 left = 10 days.
        val sessions = (0 until 28 step 2).map { session(it.toLong(), 20) }
        val estimate = PaceCalculator.estimate(sessions, remainingPages = 100, today)
        assertEquals(PaceEstimate(daysRemaining = 10, finishEpochDay = today + 10), estimate)
    }

    @Test
    fun tooFewSessionsShowsNoEstimate() {
        val sessions = listOf(session(0, 50), session(1, 50))
        assertNull(PaceCalculator.estimate(sessions, remainingPages = 100, today))
        assertNull(PaceCalculator.estimate(emptyList(), remainingPages = 100, today))
    }

    @Test
    fun longPauseDropsOldSessionsOutOfWindow() {
        // Plenty of reading, but all of it more than 28 days ago.
        val sessions = (40 until 60).map { session(it.toLong(), 20) }
        assertNull(PaceCalculator.estimate(sessions, remainingPages = 100, today))
    }

    @Test
    fun finishedBookShowsNoEstimate() {
        val sessions = (0 until 10).map { session(it.toLong(), 20) }
        assertNull(PaceCalculator.estimate(sessions, remainingPages = 0, today))
    }

    @Test
    fun nearlyFinishedBookRoundsUpToAtLeastOneDay() {
        // 3 sessions of 1 page in the window: pace is slow, but 1 page
        // left still rounds up to a whole number of days, never zero.
        val sessions = listOf(session(0, 1), session(1, 1), session(2, 1))
        val estimate = PaceCalculator.estimate(sessions, remainingPages = 1, today)
        // ceil(1 / (3/28)) = ceil(9.33) = 10
        assertEquals(10, estimate?.daysRemaining)
        assertEquals(today + 10, estimate?.finishEpochDay)
    }

    @Test
    fun futureSessionsAreIgnored() {
        val sessions = listOf(session(-1, 100), session(-2, 100), session(-3, 100))
        assertNull(PaceCalculator.estimate(sessions, remainingPages = 100, today))
    }
}
