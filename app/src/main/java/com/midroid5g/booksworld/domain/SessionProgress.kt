package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.ReadingSession

/** Why a session edit was rejected, so the UI can show a precise message. */
enum class SessionError {
    NON_POSITIVE_PAGES,
    FUTURE_DATE,
    EXCEEDS_PAGE_COUNT,
}

/** Book progress derived from its sessions, the single source of truth. */
data class SessionProgress(
    val currentPage: Int,
    /** Epoch day of the session that completed the book, or null while unfinished. */
    val finishedOnEpochDay: Long?,
)

/**
 * Pure session arithmetic: progress and finish date are always recalculated
 * from the sessions themselves, so correcting a session repairs everything
 * that was derived from it.
 */
object SessionProgressCalculator {

    fun recalculate(pageCount: Int, sessions: List<ReadingSession>): SessionProgress {
        val total = sessions.sumOf { it.pagesRead.coerceAtLeast(0) }
        val currentPage = total.coerceIn(0, pageCount.coerceAtLeast(0))
        if (pageCount <= 0 || total < pageCount) {
            return SessionProgress(currentPage = currentPage, finishedOnEpochDay = null)
        }
        // The completing session is the first one, in reading order, whose
        // cumulative pages reach the end of the book.
        var cumulative = 0
        val completing = sessions
            .sortedWith(compareBy({ it.readOn }, { it.createdAt }, { it.id }))
            .firstOrNull { session ->
                cumulative += session.pagesRead.coerceAtLeast(0)
                cumulative >= pageCount
            }
        return SessionProgress(
            currentPage = currentPage,
            finishedOnEpochDay = completing?.readOn,
        )
    }

    /**
     * Validates one session against the rest of the book. [otherSessionsTotal]
     * is the sum of every other session of the same book.
     */
    fun validate(
        pages: Int,
        readOnEpochDay: Long,
        todayEpochDay: Long,
        otherSessionsTotal: Int,
        pageCount: Int,
    ): SessionError? = when {
        pages <= 0 -> SessionError.NON_POSITIVE_PAGES
        readOnEpochDay > todayEpochDay -> SessionError.FUTURE_DATE
        otherSessionsTotal + pages > pageCount -> SessionError.EXCEEDS_PAGE_COUNT
        else -> null
    }
}
