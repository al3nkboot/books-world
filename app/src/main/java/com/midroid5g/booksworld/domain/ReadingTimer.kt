package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.ReadingSession

/** Pure helpers for the reading session timer. Durations are never stored. */
object ReadingTimer {

    /** "MM:SS" under an hour, "H:MM:SS" above it. Digits stay ASCII here. */
    fun formatDuration(totalSeconds: Long): String {
        val seconds = totalSeconds.coerceAtLeast(0)
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val rest = seconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, rest)
        } else {
            "%02d:%02d".format(minutes, rest)
        }
    }

    /**
     * Suggested pages when the timer stops: what is left of today's goal,
     * else the last amount logged for this book, else 1. Always clamped to
     * the pages left in the book.
     */
    fun suggestedPages(
        goalRemaining: Int,
        lastLoggedPages: Int?,
        bookRemaining: Int,
    ): Int {
        if (bookRemaining <= 0) return 0
        val base = when {
            goalRemaining > 0 -> goalRemaining
            lastLoggedPages != null && lastLoggedPages > 0 -> lastLoggedPages
            else -> 1
        }
        return base.coerceIn(1, bookRemaining)
    }
}

/** Picks the book shown on the home-screen widget. */
object WidgetBookPicker {

    fun pick(books: List<Book>, sessions: List<ReadingSession>): Book? {
        val unfinished = books.filter { it.status() != BookStatus.FINISHED }
        if (unfinished.isEmpty()) return null
        val byId = unfinished.associateBy { it.id }
        val latestSession = sessions
            .filter { it.bookId in byId }
            .maxWithOrNull(compareBy({ it.readOn }, { it.createdAt }))
        if (latestSession != null) return byId[latestSession.bookId]
        return unfinished
            .filter { it.status() == BookStatus.READING }
            .maxByOrNull { it.addedAt }
            ?: unfinished.maxByOrNull { it.addedAt }
    }
}
