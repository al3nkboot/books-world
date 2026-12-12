package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.ReadingSession
import java.util.Locale

/** How the library list is ordered. Persisted in settings and backups. */
enum class LibrarySort {
    RECENTLY_ADDED,
    RECENTLY_READ,
    TITLE,
    AUTHOR,
    PROGRESS,
    RATING,
}

object LibrarySorter {

    /**
     * Orders [books] by [sort]. [sessions] is only consulted for
     * [LibrarySort.RECENTLY_READ], where books without sessions go last.
     * Every order falls back to newest-added first so ties are stable and
     * predictable.
     */
    fun sort(
        books: List<Book>,
        sessions: List<ReadingSession>,
        sort: LibrarySort,
    ): List<Book> {
        val byNewest = compareByDescending<Book> { it.addedAt }
            .thenByDescending { it.id }
        return when (sort) {
            LibrarySort.RECENTLY_ADDED -> books.sortedWith(byNewest)
            LibrarySort.RECENTLY_READ -> {
                val lastReadOn = sessions.groupBy { it.bookId }
                    .mapValues { (_, bookSessions) -> bookSessions.maxOf { it.readOn } }
                books.sortedWith(
                    compareByDescending<Book> { lastReadOn[it.id] ?: Long.MIN_VALUE }
                        .then(byNewest),
                )
            }
            LibrarySort.TITLE -> books.sortedWith(
                compareBy<Book> { it.title.lowercase(Locale.ROOT) }.then(byNewest),
            )
            LibrarySort.AUTHOR -> books.sortedWith(
                compareBy<Book> { it.author.isNullOrBlank() }
                    .thenBy { it.author?.lowercase(Locale.ROOT).orEmpty() }
                    .thenBy { it.title.lowercase(Locale.ROOT) }
                    .then(byNewest),
            )
            LibrarySort.PROGRESS -> books.sortedWith(
                compareByDescending<Book> {
                    if (it.pageCount <= 0) 0.0
                    else it.currentPage.coerceAtMost(it.pageCount).toDouble() / it.pageCount
                }.then(byNewest),
            )
            LibrarySort.RATING -> books.sortedWith(
                compareByDescending<Book> { it.overallRating ?: Int.MIN_VALUE }
                    .then(byNewest),
            )
        }
    }
}
