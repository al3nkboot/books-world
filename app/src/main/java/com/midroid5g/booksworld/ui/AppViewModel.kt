package com.midroid5g.booksworld.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.midroid5g.booksworld.BooksWorldApp
import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.BookCriterionRating
import com.midroid5g.booksworld.data.Quote
import com.midroid5g.booksworld.data.ReadingSession
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.Settings
import com.midroid5g.booksworld.domain.remainingPages
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as BooksWorldApp
    private val dao = app.database.readingDao()

    val settings: StateFlow<Settings> =
        app.settings.flow.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val books: StateFlow<List<Book>> =
        dao.books().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val sessions: StateFlow<List<ReadingSession>> =
        dao.sessions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val quotes: StateFlow<List<Quote>> =
        dao.quotes().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val criteria: StateFlow<List<BookCriterionRating>> =
        dao.criterionRatings().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** One-shot message for snackbars. */
    val message = MutableStateFlow<String?>(null)

    fun notify(text: String) {
        message.value = text
    }

    fun clearMessage() {
        message.value = null
    }

    fun saveSettings(settings: Settings) {
        viewModelScope.launch {
            app.settings.save(settings)
            if (settings.reminderEnabled) {
                app.reminders.schedule(settings.reminderHour, settings.reminderMinute)
            } else {
                app.reminders.cancel()
            }
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val ok = app.backup.export(uri)
            message.value = app.getString(
                if (ok) R.string.backup_done else R.string.backup_failed,
            )
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val ok = app.backup.import(uri)
            if (ok) {
                val restored = app.settings.flow.first()
                if (restored.reminderEnabled) {
                    app.reminders.schedule(restored.reminderHour, restored.reminderMinute)
                } else {
                    app.reminders.cancel()
                }
            }
            message.value = app.getString(
                if (ok) R.string.restore_done else R.string.restore_failed,
            )
        }
    }

    fun bookFlow(bookId: Long): Flow<Book?> = dao.book(bookId)

    fun saveBook(
        bookId: Long?,
        title: String,
        author: String?,
        pageCount: Int,
        coverUri: Uri?,
        removeCover: Boolean,
    ) {
        viewModelScope.launch {
            val id = bookId ?: dao.insertBook(
                Book(title = title, author = author, pageCount = pageCount),
            )
            val book = dao.bookOnce(id) ?: return@launch
            var cover = book.coverInternalPath
            if (removeCover || coverUri != null) {
                app.covers.delete(cover)
                cover = null
            }
            if (coverUri != null) cover = app.covers.save(id, coverUri)
            val page = book.currentPage.coerceAtMost(pageCount)
            dao.updateBook(
                book.copy(
                    title = title,
                    author = author,
                    pageCount = pageCount,
                    coverInternalPath = cover,
                    currentPage = page,
                    finishedAt = if (page >= pageCount) book.finishedAt ?: System.currentTimeMillis() else null,
                ),
            )
        }
    }

    fun logPages(bookId: Long, pages: Int) {
        if (pages <= 0) return
        viewModelScope.launch {
            val book = dao.bookOnce(bookId) ?: return@launch
            val allowed = minOf(pages, book.remainingPages())
            if (allowed <= 0) return@launch
            dao.insertSession(
                ReadingSession(
                    bookId = bookId,
                    pagesRead = allowed,
                    readOn = LocalDate.now().toEpochDay(),
                ),
            )
            val newPage = book.currentPage + allowed
            val finished = newPage >= book.pageCount
            dao.updateBook(
                book.copy(
                    currentPage = newPage,
                    finishedAt = if (finished) book.finishedAt ?: System.currentTimeMillis() else book.finishedAt,
                ),
            )
            message.value = if (finished) {
                app.getString(R.string.home_book_finished)
            } else {
                app.resources.getQuantityString(R.plurals.home_logged, allowed, allowed)
            }
        }
    }

    fun setOverallRating(bookId: Long, rating: Int?) {
        viewModelScope.launch {
            val book = dao.bookOnce(bookId) ?: return@launch
            dao.updateBook(book.copy(overallRating = rating))
        }
    }

    fun setCriterionRating(bookId: Long, key: String, stars: Int?) {
        viewModelScope.launch {
            if (stars == null) {
                dao.deleteCriterionRating(bookId, key)
            } else {
                dao.insertCriterionRating(BookCriterionRating(bookId, key, stars))
            }
        }
    }

    fun addQuote(bookId: Long, text: String, page: Int?) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insertQuote(Quote(bookId = bookId, text = text.trim(), pageNumber = page))
        }
    }

    fun deleteQuote(quoteId: Long) {
        viewModelScope.launch { dao.deleteQuote(quoteId) }
    }

    fun deleteBook(bookId: Long) {
        viewModelScope.launch {
            val book = dao.bookOnce(bookId)
            app.covers.delete(book?.coverInternalPath)
            dao.deleteBook(bookId)
        }
    }
}
