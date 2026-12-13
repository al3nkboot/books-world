package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.ReadingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class YearRecapTest {

    private fun session(bookId: Long, date: LocalDate, pages: Int) = ReadingSession(
        bookId = bookId,
        pagesRead = pages,
        readOn = date.toEpochDay(),
        createdAt = date.toEpochDay(),
    )

    private fun book(id: Long, author: String?, finished: LocalDate? = null) = Book(
        id = id,
        title = "Book $id",
        author = author,
        pageCount = 300,
        currentPage = if (finished != null) 300 else 10,
        finishedAt = finished?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli(),
    )

    @Test
    fun emptyYearIsAllZero() {
        val recap = YearRecapCalculator.compute(2026, emptyList(), emptyList())
        assertEquals(0, recap.totalPages)
        assertEquals(0, recap.readingDays)
        assertEquals(0, recap.longestStreak)
        assertNull(recap.bestDayEpochDay)
        assertEquals(List(12) { 0 }, recap.pagesByMonth)
        assertEquals(emptyList<AuthorPages>(), recap.topAuthors)
    }

    @Test
    fun aggregatesMonthsStreakBestDayAndAuthors() {
        val books = listOf(
            book(1, "Author A", LocalDate.of(2026, 3, 1)),
            book(2, "Author B"),
            book(3, "Author A", LocalDate.of(2025, 12, 31)),
        )
        val sessions = listOf(
            session(1, LocalDate.of(2026, 1, 1), 10),
            session(1, LocalDate.of(2026, 1, 2), 20),
            session(2, LocalDate.of(2026, 1, 3), 5),
            session(2, LocalDate.of(2026, 2, 29 - 1), 40),
            session(1, LocalDate.of(2025, 12, 31), 99),
            session(1, LocalDate.of(2027, 1, 1), 99),
        )
        val recap = YearRecapCalculator.compute(2026, books, sessions)
        assertEquals(1, recap.finishedBooks)
        assertEquals(75, recap.totalPages)
        assertEquals(4, recap.readingDays)
        assertEquals(3, recap.longestStreak)
        assertEquals(LocalDate.of(2026, 2, 28).toEpochDay(), recap.bestDayEpochDay)
        assertEquals(40, recap.bestDayPages)
        assertEquals(35, recap.pagesByMonth[0])
        assertEquals(40, recap.pagesByMonth[1])
        assertEquals(
            listOf(AuthorPages("Author B", 45), AuthorPages("Author A", 30)),
            recap.topAuthors,
        )
    }

    @Test
    fun leapDayAndAuthorTieBreakAlphabetically() {
        val books = listOf(book(1, "Zed"), book(2, "Alpha"))
        val sessions = listOf(
            session(1, LocalDate.of(2024, 2, 29), 10),
            session(2, LocalDate.of(2024, 2, 29), 10),
        )
        val recap = YearRecapCalculator.compute(2024, books, sessions)
        assertEquals(1, recap.readingDays)
        assertEquals(20, recap.pagesByMonth[1])
        assertEquals(listOf("Alpha", "Zed"), recap.topAuthors.map { it.author })
    }
}

class ReadingTimerTest {

    @Test
    fun formatsDurations() {
        assertEquals("00:00", ReadingTimer.formatDuration(0))
        assertEquals("01:05", ReadingTimer.formatDuration(65))
        assertEquals("59:59", ReadingTimer.formatDuration(3599))
        assertEquals("1:00:00", ReadingTimer.formatDuration(3600))
        assertEquals("2:03:04", ReadingTimer.formatDuration(7384))
        assertEquals("00:00", ReadingTimer.formatDuration(-5))
    }

    @Test
    fun suggestionPrefersGoalThenLastLogged() {
        assertEquals(12, ReadingTimer.suggestedPages(12, 30, 100))
        assertEquals(30, ReadingTimer.suggestedPages(0, 30, 100))
        assertEquals(1, ReadingTimer.suggestedPages(0, null, 100))
        assertEquals(8, ReadingTimer.suggestedPages(50, null, 8))
        assertEquals(0, ReadingTimer.suggestedPages(50, 10, 0))
    }
}

class WidgetBookPickerTest {

    private fun book(id: Long, current: Int, addedAt: Long, shelf: String? = null) = Book(
        id = id,
        title = "Book $id",
        pageCount = 100,
        currentPage = current,
        addedAt = addedAt,
        shelf = shelf,
    )

    @Test
    fun noBooksNoPick() {
        assertNull(WidgetBookPicker.pick(emptyList(), emptyList()))
    }

    @Test
    fun finishedOnlyNoPick() {
        assertNull(WidgetBookPicker.pick(listOf(book(1, 100, 1)), emptyList()))
    }

    @Test
    fun latestSessionWins() {
        val books = listOf(book(1, 10, 100), book(2, 20, 200))
        val sessions = listOf(
            ReadingSession(bookId = 1, pagesRead = 5, readOn = 10, createdAt = 1),
            ReadingSession(bookId = 2, pagesRead = 5, readOn = 9, createdAt = 2),
        )
        assertEquals(1L, WidgetBookPicker.pick(books, sessions)?.id)
    }

    @Test
    fun withoutSessionsPicksReadingThenNewest() {
        val books = listOf(book(1, 0, 300), book(2, 10, 100))
        assertEquals(2L, WidgetBookPicker.pick(books, emptyList())?.id)
        val onlyNew = listOf(book(1, 0, 100), book(2, 0, 200))
        assertEquals(2L, WidgetBookPicker.pick(onlyNew, emptyList())?.id)
    }
}

class ShelfStatusTest {

    @Test
    fun explicitShelfWinsOverProgress() {
        val later = Book(title = "A", pageCount = 100, currentPage = 40, shelf = "WANT_TO_READ")
        val abandoned = Book(title = "B", pageCount = 100, currentPage = 0, shelf = "ABANDONED")
        assertEquals(BookStatus.WANT_TO_READ, later.status())
        assertEquals(BookStatus.ABANDONED, abandoned.status())
    }

    @Test
    fun noShelfKeepsDerivedStatus() {
        assertEquals(
            BookStatus.NEW,
            Book(title = "A", pageCount = 100, currentPage = 0).status(),
        )
        assertEquals(
            BookStatus.READING,
            Book(title = "A", pageCount = 100, currentPage = 5).status(),
        )
        assertEquals(
            BookStatus.FINISHED,
            Book(title = "A", pageCount = 100, currentPage = 100).status(),
        )
    }
}
