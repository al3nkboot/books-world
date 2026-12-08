package com.midroid5g.booksworld

import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.BookCriterionRating
import com.midroid5g.booksworld.data.Quote
import com.midroid5g.booksworld.data.ReadingSession
import java.time.LocalDate

/**
 * LOCAL ONLY — never committed. Fills the debug build with sample data so the Play listing
 * screenshots show a real app screen instead of three empty states.
 */
suspend fun seedForScreenshots(app: BooksWorldApp) {
    val dao = app.database.readingDao()
    if (dao.allBooksOnce().isNotEmpty()) return
    val today = LocalDate.now()

    val khaldun = dao.insertBook(
        Book(
            title = "المقدمة",
            author = "عبد الرحمن بن خلدون",
            pageCount = 480,
            currentPage = 132,
            addedAt = today.minusDays(40).toEpochDay() * 86_400_000L,
            overallRating = 5,
        ),
    )
    val ayyam = dao.insertBook(
        Book(
            title = "الأيام",
            author = "طه حسين",
            pageCount = 320,
            currentPage = 320,
            addedAt = today.minusDays(60).toEpochDay() * 86_400_000L,
            finishedAt = today.minusDays(3).toEpochDay() * 86_400_000L,
            overallRating = 5,
        ),
    )
    dao.insertBook(
        Book(
            title = "رجال في الشمس",
            author = "غسان كنفاني",
            pageCount = 160,
            currentPage = 48,
            addedAt = today.minusDays(12).toEpochDay() * 86_400_000L,
        ),
    )

    val pages = listOf(18, 24, 0, 22, 30, 16, 0, 26, 28, 20, 0, 24, 12, 30, 22, 0, 20, 26, 24, 18, 0, 28, 22)
    pages.forEachIndexed { index, count ->
        if (count == 0) return@forEachIndexed
        val day = today.minusDays((pages.size - index).toLong())
        dao.insertSession(
            ReadingSession(
                bookId = if (index % 3 == 0) khaldun else ayyam,
                pagesRead = count,
                readOn = day.toEpochDay(),
            ),
        )
    }
    dao.insertSession(ReadingSession(bookId = khaldun, pagesRead = 14, readOn = today.toEpochDay()))

    dao.insertQuote(Quote(bookId = khaldun, text = "الظلم مؤذن بخراب العمران.", pageNumber = 41))
    dao.insertQuote(Quote(bookId = ayyam, text = "وكان الأمل يسبقني إلى المدرسة كل صباح.", pageNumber = 12))

    dao.insertCriterionRating(BookCriterionRating(khaldun, "style", 5))
    dao.insertCriterionRating(BookCriterionRating(khaldun, "idea", 5))
    dao.insertCriterionRating(BookCriterionRating(ayyam, "style", 4))
}
