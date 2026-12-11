package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.ReadingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class SessionProgressTest {

    private var nextId = 1L

    private fun session(pages: Int, date: String, createdAt: Long = 0): ReadingSession =
        ReadingSession(
            id = nextId++,
            bookId = 1,
            pagesRead = pages,
            readOn = LocalDate.parse(date).toEpochDay(),
            createdAt = createdAt,
        )

    @Test
    fun progressIsTheSumOfSessions() {
        val progress = SessionProgressCalculator.recalculate(
            pageCount = 300,
            sessions = listOf(
                session(20, "2026-12-01"),
                session(15, "2026-12-02"),
                session(10, "2026-12-04"),
            ),
        )
        assertEquals(45, progress.currentPage)
        assertNull(progress.finishedOnEpochDay)
    }

    @Test
    fun noSessionsMeansNoProgress() {
        val progress = SessionProgressCalculator.recalculate(300, emptyList())
        assertEquals(0, progress.currentPage)
        assertNull(progress.finishedOnEpochDay)
    }

    @Test
    fun finishingSessionSetsTheFinishDate() {
        val progress = SessionProgressCalculator.recalculate(
            pageCount = 100,
            sessions = listOf(
                session(60, "2026-12-01"),
                session(40, "2026-12-03"),
            ),
        )
        assertEquals(100, progress.currentPage)
        assertEquals(
            LocalDate.parse("2026-12-03").toEpochDay(),
            progress.finishedOnEpochDay,
        )
    }

    @Test
    fun backdatedFinishingSessionMovesTheFinishDateBack() {
        // Sessions arrive newest first from the database; reading order decides.
        val progress = SessionProgressCalculator.recalculate(
            pageCount = 90,
            sessions = listOf(
                session(10, "2026-12-10"),
                session(50, "2026-12-01"),
                session(40, "2026-12-05"),
            ),
        )
        assertEquals(90, progress.currentPage)
        assertEquals(
            LocalDate.parse("2026-12-05").toEpochDay(),
            progress.finishedOnEpochDay,
        )
    }

    @Test
    fun correctingBelowTheEndClearsTheFinishDate() {
        val before = listOf(
            session(60, "2026-12-01"),
            session(40, "2026-12-03"),
        )
        val corrected = before.dropLast(1) + before.last().copy(pagesRead = 25)
        val progress = SessionProgressCalculator.recalculate(100, corrected)
        assertEquals(85, progress.currentPage)
        assertNull(progress.finishedOnEpochDay)
    }

    @Test
    fun deletingTheFinishingSessionClearsTheFinishDate() {
        val sessions = listOf(session(60, "2026-12-01"))
        val progress = SessionProgressCalculator.recalculate(100, sessions)
        assertEquals(60, progress.currentPage)
        assertNull(progress.finishedOnEpochDay)
    }

    @Test
    fun progressNeverExceedsTheBook() {
        val progress = SessionProgressCalculator.recalculate(
            pageCount = 100,
            sessions = listOf(session(90, "2026-12-01"), session(30, "2026-12-02")),
        )
        assertEquals(100, progress.currentPage)
        assertEquals(
            LocalDate.parse("2026-12-02").toEpochDay(),
            progress.finishedOnEpochDay,
        )
    }

    @Test
    fun sameDaySessionsCompleteInCreationOrder() {
        val progress = SessionProgressCalculator.recalculate(
            pageCount = 100,
            sessions = listOf(
                session(50, "2026-12-01", createdAt = 200),
                session(50, "2026-12-01", createdAt = 100),
                session(10, "2026-12-02", createdAt = 300),
            ),
        )
        assertEquals(
            LocalDate.parse("2026-12-01").toEpochDay(),
            progress.finishedOnEpochDay,
        )
    }

    @Test
    fun validationRejectsNonPositivePages() {
        assertEquals(
            SessionError.NON_POSITIVE_PAGES,
            validate(pages = 0),
        )
        assertEquals(
            SessionError.NON_POSITIVE_PAGES,
            validate(pages = -5),
        )
    }

    @Test
    fun validationRejectsFutureDates() {
        assertEquals(
            SessionError.FUTURE_DATE,
            validate(pages = 10, date = "2026-12-12"),
        )
    }

    @Test
    fun validationRejectsTotalsBeyondTheBook() {
        assertEquals(
            SessionError.EXCEEDS_PAGE_COUNT,
            validate(pages = 41, otherSessionsTotal = 60, pageCount = 100),
        )
    }

    @Test
    fun validationAcceptsExactCompletionAndBackdating() {
        assertNull(validate(pages = 40, otherSessionsTotal = 60, pageCount = 100))
        assertNull(validate(pages = 10, date = "2026-11-01"))
        assertNull(validate(pages = 10, date = "2026-12-11"))
    }

    private fun validate(
        pages: Int,
        date: String = "2026-12-10",
        otherSessionsTotal: Int = 0,
        pageCount: Int = 300,
    ): SessionError? = SessionProgressCalculator.validate(
        pages = pages,
        readOnEpochDay = LocalDate.parse(date).toEpochDay(),
        todayEpochDay = LocalDate.parse("2026-12-11").toEpochDay(),
        otherSessionsTotal = otherSessionsTotal,
        pageCount = pageCount,
    )
}
