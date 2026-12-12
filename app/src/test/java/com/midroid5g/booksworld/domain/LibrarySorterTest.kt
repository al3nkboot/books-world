package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.ReadingSession
import org.junit.Assert.assertEquals
import org.junit.Test

class LibrarySorterTest {

    private fun book(
        id: Long,
        title: String = "Book $id",
        author: String? = null,
        pageCount: Int = 100,
        currentPage: Int = 0,
        addedAt: Long = id,
        rating: Int? = null,
    ) = Book(
        id = id,
        title = title,
        author = author,
        pageCount = pageCount,
        currentPage = currentPage,
        addedAt = addedAt,
        overallRating = rating,
    )

    private fun ids(books: List<Book>) = books.map { it.id }

    @Test
    fun recentlyAddedIsNewestFirst() {
        val books = listOf(book(1, addedAt = 10), book(2, addedAt = 30), book(3, addedAt = 20))
        assertEquals(
            listOf(2L, 3L, 1L),
            ids(LibrarySorter.sort(books, emptyList(), LibrarySort.RECENTLY_ADDED)),
        )
    }

    @Test
    fun recentlyReadUsesLatestSessionAndPutsUnreadLast() {
        val books = listOf(book(1, addedAt = 30), book(2, addedAt = 20), book(3, addedAt = 10))
        val sessions = listOf(
            ReadingSession(id = 1, bookId = 3, pagesRead = 5, readOn = 100, createdAt = 0),
            ReadingSession(id = 2, bookId = 3, pagesRead = 5, readOn = 90, createdAt = 0),
            ReadingSession(id = 3, bookId = 2, pagesRead = 5, readOn = 110, createdAt = 0),
        )
        // Book 2 read most recently, then book 3; book 1 has no sessions.
        assertEquals(
            listOf(2L, 3L, 1L),
            ids(LibrarySorter.sort(books, sessions, LibrarySort.RECENTLY_READ)),
        )
    }

    @Test
    fun titleAndAuthorSortAlphabeticallyWithMissingAuthorLast() {
        val books = listOf(
            book(1, title = "banana", author = null),
            book(2, title = "Apple", author = "Zaid"),
            book(3, title = "cherry", author = "ahmed"),
        )
        assertEquals(
            listOf(2L, 1L, 3L),
            ids(LibrarySorter.sort(books, emptyList(), LibrarySort.TITLE)),
        )
        assertEquals(
            listOf(3L, 2L, 1L),
            ids(LibrarySorter.sort(books, emptyList(), LibrarySort.AUTHOR)),
        )
    }

    @Test
    fun progressSortsByFractionRead() {
        val books = listOf(
            book(1, pageCount = 100, currentPage = 90),
            book(2, pageCount = 10, currentPage = 10),
            book(3, pageCount = 200, currentPage = 20),
        )
        assertEquals(
            listOf(2L, 1L, 3L),
            ids(LibrarySorter.sort(books, emptyList(), LibrarySort.PROGRESS)),
        )
    }

    @Test
    fun ratingSortsHighestFirstWithUnratedLast() {
        val books = listOf(
            book(1, rating = null, addedAt = 30),
            book(2, rating = 5, addedAt = 10),
            book(3, rating = 3, addedAt = 20),
        )
        assertEquals(
            listOf(2L, 3L, 1L),
            ids(LibrarySorter.sort(books, emptyList(), LibrarySort.RATING)),
        )
    }
}
