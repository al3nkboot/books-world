package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.ReadingSession
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class AuthorPages(val author: String, val pages: Int)

data class YearRecap(
    val year: Int,
    val finishedBooks: Int = 0,
    val totalPages: Int = 0,
    val readingDays: Int = 0,
    val longestStreak: Int = 0,
    val bestDayEpochDay: Long? = null,
    val bestDayPages: Int = 0,
    val pagesByMonth: List<Int> = List(12) { 0 },
    val topAuthors: List<AuthorPages> = emptyList(),
)

/** Pure yearly aggregation over recorded sessions and finish dates. Gregorian years. */
object YearRecapCalculator {

    fun compute(
        year: Int,
        books: List<Book>,
        sessions: List<ReadingSession>,
        zone: ZoneId = ZoneId.systemDefault(),
    ): YearRecap {
        val yearSessions = sessions.filter {
            LocalDate.ofEpochDay(it.readOn).year == year && it.pagesRead > 0
        }
        val pagesByDay = yearSessions
            .groupBy { LocalDate.ofEpochDay(it.readOn) }
            .mapValues { entry -> entry.value.sumOf { it.pagesRead } }

        var longest = 0
        var run = 0
        var day = LocalDate.of(year, 1, 1)
        val lastDay = LocalDate.of(year, 12, 31)
        while (!day.isAfter(lastDay)) {
            run = if ((pagesByDay[day] ?: 0) > 0) run + 1 else 0
            if (run > longest) longest = run
            day = day.plusDays(1)
        }

        val best = pagesByDay.entries.maxWithOrNull(
            compareBy<Map.Entry<LocalDate, Int>> { it.value }.thenBy { it.key },
        )

        val authorByBook = books.associate { it.id to it.author?.trim().orEmpty() }
        val topAuthors = yearSessions
            .groupBy { authorByBook[it.bookId].orEmpty() }
            .filterKeys { it.isNotBlank() }
            .map { (author, list) -> AuthorPages(author, list.sumOf { it.pagesRead }) }
            .sortedWith(compareByDescending<AuthorPages> { it.pages }.thenBy { it.author })
            .take(3)

        return YearRecap(
            year = year,
            finishedBooks = books.count { book ->
                book.finishedAt?.let {
                    Instant.ofEpochMilli(it).atZone(zone).toLocalDate().year == year
                } == true
            },
            totalPages = yearSessions.sumOf { it.pagesRead },
            readingDays = pagesByDay.size,
            longestStreak = longest,
            bestDayEpochDay = best?.key?.toEpochDay(),
            bestDayPages = best?.value ?: 0,
            pagesByMonth = (1..12).map { month ->
                yearSessions
                    .filter { LocalDate.ofEpochDay(it.readOn).monthValue == month }
                    .sumOf { it.pagesRead }
            },
            topAuthors = topAuthors,
        )
    }
}
