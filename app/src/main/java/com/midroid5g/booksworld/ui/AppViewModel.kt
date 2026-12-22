package com.midroid5g.booksworld.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.midroid5g.booksworld.BooksWorldApp
import com.midroid5g.booksworld.LanguageContext
import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.BookCriterionRating
import com.midroid5g.booksworld.data.BookTag
import com.midroid5g.booksworld.data.Quote
import com.midroid5g.booksworld.data.Tag
import com.midroid5g.booksworld.data.ReadingSession
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.AppLanguage
import com.midroid5g.booksworld.domain.SessionError
import com.midroid5g.booksworld.domain.SessionProgressCalculator
import com.midroid5g.booksworld.domain.BookStatus
import com.midroid5g.booksworld.domain.Settings
import com.midroid5g.booksworld.widget.ReadingWidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicLong

/** One-shot snackbar event, optionally carrying an action such as Undo. */
data class UiMessage(
    val id: Long,
    val text: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
)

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

    val tags: StateFlow<List<Tag>> =
        dao.tags().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val bookTags: StateFlow<List<BookTag>> =
        dao.bookTags().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Running reading timer: book plus start instant. Never persisted. */
    data class TimerState(val bookId: Long, val startedAtMillis: Long)

    val timer = MutableStateFlow<TimerState?>(null)

    fun startTimer(bookId: Long) {
        timer.value = TimerState(bookId, System.currentTimeMillis())
    }

    fun cancelTimer() {
        timer.value = null
    }

    /** Stops the timer and returns elapsed seconds, or null if not running. */
    fun stopTimer(): Long? {
        val state = timer.value ?: return null
        timer.value = null
        return ((System.currentTimeMillis() - state.startedAtMillis) / 1000)
            .coerceAtLeast(0)
    }

    fun setShelf(bookId: Long, shelf: BookStatus?) {
        viewModelScope.launch {
            val book = dao.bookOnce(bookId) ?: return@launch
            dao.updateBook(book.copy(shelf = shelf?.name))
            ReadingWidgetUpdater.update(app)
        }
    }

    fun addTag(bookId: Long, rawName: String) {
        val name = rawName.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            val existing = dao.tagByName(name)
            val tagId = existing?.id ?: dao.insertTag(Tag(name = name))
            if (tagId > 0) dao.insertBookTag(BookTag(bookId, tagId))
        }
    }

    fun removeTag(bookId: Long, tagId: Long) {
        viewModelScope.launch { dao.deleteBookTag(bookId, tagId) }
    }

    /** One-shot message for snackbars. */
    val message = MutableStateFlow<UiMessage?>(null)
    private val messageIds = AtomicLong(0)

    /** Incremented when a backup restore changes the saved language. */
    val languageRefresh = MutableStateFlow(0)

    fun notify(
        text: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
    ) {
        message.value = UiMessage(
            id = messageIds.incrementAndGet(),
            text = text,
            actionLabel = actionLabel,
            onAction = onAction,
        )
    }

    fun clearMessage(id: Long? = null) {
        if (id == null || message.value?.id == id) message.value = null
    }

    private fun localizedText(id: Int, vararg args: Any): String =
        LanguageContext.wrap(app).getString(id, *args)

    private fun localizedQuantity(id: Int, quantity: Int, vararg args: Any): String =
        LanguageContext.wrap(app).resources.getQuantityString(id, quantity, *args)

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

    /**
     * Persists the language choice. The mirror is written synchronously so
     * the activity can recreate immediately and read the new language in
     * attachBaseContext; the caller is responsible for recreating.
     */
    fun setLanguage(language: AppLanguage) {
        LanguageContext.persist(app, language)
        saveSettings(settings.value.copy(language = language))
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val ok = app.backup.export(uri)
            notify(
                localizedText(
                    if (ok) R.string.backup_done else R.string.backup_failed,
                ),
            )
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val previousLanguage = app.settings.flow.first().language
            val ok = app.backup.import(uri)
            if (ok) {
                ReadingWidgetUpdater.update(app)
                val restored = app.settings.flow.first()
                if (restored.reminderEnabled) {
                    app.reminders.schedule(restored.reminderHour, restored.reminderMinute)
                } else {
                    app.reminders.cancel()
                }
                if (restored.language != previousLanguage) {
                    languageRefresh.value += 1
                }
            }
            notify(
                localizedText(
                    if (ok) R.string.restore_done else R.string.restore_failed,
                ),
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

    fun logPages(
        bookId: Long,
        pages: Int,
        readOnEpochDay: Long = LocalDate.now().toEpochDay(),
    ) {
        if (pages <= 0) return
        if (readOnEpochDay > LocalDate.now().toEpochDay()) {
            notify(localizedText(R.string.error_session_future_date))
            return
        }
        viewModelScope.launch {
            var loggedSessionId: Long? = null
            var loggedPages = 0
            var finished = false
            app.database.withTransaction {
                val book = dao.bookOnce(bookId) ?: return@withTransaction
                val total = dao.sessionsForBookOnce(bookId).sumOf { it.pagesRead }
                // Quick logging clamps to the pages left; the message below
                // always shows the amount that was actually recorded.
                val allowed = minOf(pages, book.pageCount - total)
                if (allowed <= 0) return@withTransaction
                loggedSessionId = dao.insertSession(
                    ReadingSession(
                        bookId = bookId,
                        pagesRead = allowed,
                        readOn = readOnEpochDay,
                    ),
                )
                loggedPages = allowed
                finished = total + allowed >= book.pageCount
                recalculateBook(book.copy(shelf = null))
            }
            ReadingWidgetUpdater.update(app)
            val sessionId = loggedSessionId ?: return@launch
            notify(
                text = if (finished) {
                    localizedText(R.string.home_book_finished)
                } else {
                    localizedQuantity(
                        R.plurals.home_logged,
                        loggedPages,
                        loggedPages,
                    )
                },
                actionLabel = localizedText(R.string.action_undo),
                onAction = { undoLog(sessionId, bookId) },
            )
        }
    }

    /** Removes a just-logged session, restoring progress and streak. */
    fun undoLog(sessionId: Long, bookId: Long) {
        viewModelScope.launch {
            var deleted = false
            app.database.withTransaction {
                val book = dao.bookOnce(bookId) ?: return@withTransaction
                if (dao.deleteSession(sessionId) > 0) {
                    deleted = true
                    recalculateBook(book)
                }
            }
            if (deleted) {
                ReadingWidgetUpdater.update(app)
                notify(localizedText(R.string.session_undone))
            }
        }
    }

    fun updateSession(session: ReadingSession, pages: Int, readOnEpochDay: Long) {
        viewModelScope.launch {
            var error: SessionError? = null
            var updated = false
            app.database.withTransaction {
                val book = dao.bookOnce(session.bookId) ?: return@withTransaction
                val othersTotal = dao.sessionsForBookOnce(session.bookId)
                    .filter { it.id != session.id }
                    .sumOf { it.pagesRead }
                error = SessionProgressCalculator.validate(
                    pages = pages,
                    readOnEpochDay = readOnEpochDay,
                    todayEpochDay = LocalDate.now().toEpochDay(),
                    otherSessionsTotal = othersTotal,
                    pageCount = book.pageCount,
                )
                if (error != null) return@withTransaction
                dao.updateSession(
                    session.copy(pagesRead = pages, readOn = readOnEpochDay),
                )
                recalculateBook(book)
                updated = true
            }
            if (updated) ReadingWidgetUpdater.update(app)
            when {
                error != null -> notify(sessionErrorText(error!!))
                updated -> notify(localizedText(R.string.session_updated))
            }
        }
    }

    fun deleteSession(session: ReadingSession) {
        viewModelScope.launch {
            var deleted = false
            app.database.withTransaction {
                val book = dao.bookOnce(session.bookId) ?: return@withTransaction
                if (dao.deleteSession(session.id) > 0) {
                    deleted = true
                    recalculateBook(book)
                }
            }
            if (deleted) {
                ReadingWidgetUpdater.update(app)
                notify(
                    text = localizedText(R.string.session_deleted),
                    actionLabel = localizedText(R.string.action_undo),
                    onAction = { restoreSession(session) },
                )
            }
        }
    }

    private fun restoreSession(session: ReadingSession) {
        viewModelScope.launch {
            var restored = false
            app.database.withTransaction {
                val book = dao.bookOnce(session.bookId) ?: return@withTransaction
                // The freed id may have been reused by a newer session.
                val toInsert = if (dao.sessionOnce(session.id) == null) {
                    session
                } else {
                    session.copy(id = 0)
                }
                dao.insertSession(toInsert)
                recalculateBook(book)
                restored = true
            }
            if (restored) {
                ReadingWidgetUpdater.update(app)
                notify(localizedText(R.string.session_restored))
            }
        }
    }

    /**
     * Rewrites the book's progress from its sessions. Callers run this inside
     * a transaction together with the session change itself.
     */
    private suspend fun recalculateBook(book: Book) {
        val progress = SessionProgressCalculator.recalculate(
            pageCount = book.pageCount,
            sessions = dao.sessionsForBookOnce(book.id),
        )
        dao.updateBook(
            book.copy(
                currentPage = progress.currentPage,
                finishedAt = progress.finishedOnEpochDay?.let { epochDay ->
                    LocalDate.ofEpochDay(epochDay)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                },
            ),
        )
    }

    private fun sessionErrorText(error: SessionError): String = localizedText(
        when (error) {
            SessionError.NON_POSITIVE_PAGES -> R.string.error_session_pages
            SessionError.FUTURE_DATE -> R.string.error_session_future_date
            SessionError.EXCEEDS_PAGE_COUNT -> R.string.error_session_exceeds_book
        },
    )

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


    /**
     * Adds a catalogue book to the user's library for tracking. The book
     * itself is read at the source (browser); nothing is downloaded.
     * Unknown page counts start at 100 and stay editable in book edit.
     */
    fun addFreeBook(freeBook: com.midroid5g.booksworld.data.FreeBook) {
        viewModelScope.launch {
            val exists = dao.books().first().any {
                it.title.trim().equals(freeBook.title.trim(), ignoreCase = true) &&
                    it.author?.trim().equals(freeBook.author.trim(), ignoreCase = true)
            }
            if (exists) return@launch
            dao.insertBook(
                Book(
                    title = freeBook.title,
                    author = freeBook.author,
                    pageCount = freeBook.pages.takeIf { it > 0 } ?: 100,
                    shelf = BookStatus.WANT_TO_READ.name,
                ),
            )
            notify(localizedText(R.string.free_books_added, freeBook.title))
        }
    }

    /** Download state per catalogue URL: null idle, 0f..1f progress, -1f unknown length. */
    val freeBookDownloads = MutableStateFlow<Map<String, Float>>(emptyMap())

    /** Bumped whenever a free-book file appears or disappears, to refresh cards. */
    val freeBookFilesVersion = MutableStateFlow(0)

    fun isFreeBookDownloaded(freeBook: com.midroid5g.booksworld.data.FreeBook): Boolean =
        com.midroid5g.booksworld.data.FreeBookFiles
            .downloadedFile(app.filesDir, freeBook) != null

    /**
     * Downloads a catalogue book into private storage (HTTPS, allowlisted
     * hosts only — see FreeBookFiles) and opens the reader on success.
     */
    fun downloadFreeBook(
        freeBook: com.midroid5g.booksworld.data.FreeBook,
        onReady: () -> Unit,
    ) {
        if (freeBookDownloads.value.containsKey(freeBook.url)) return
        freeBookDownloads.value += freeBook.url to -1f
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val result = runCatching {
                com.midroid5g.booksworld.data.FreeBookFiles.download(app.filesDir, freeBook) { p ->
                    freeBookDownloads.value += freeBook.url to p
                }
            }
            freeBookDownloads.value -= freeBook.url
            freeBookFilesVersion.value++
            if (result.isSuccess) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { onReady() }
            } else {
                notify(localizedText(R.string.free_books_download_failed))
            }
        }
    }

    fun deleteFreeBookFile(freeBook: com.midroid5g.booksworld.data.FreeBook) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            com.midroid5g.booksworld.data.FreeBookFiles.delete(app.filesDir, freeBook)
            freeBookFilesVersion.value++
        }
    }

    /**
     * Reflects in-app reading into the library entry when the book is in the
     * library. Only ever moves progress forward; manual session logging
     * remains the source of truth when the user logs sessions.
     */
    fun syncReaderProgress(
        freeBook: com.midroid5g.booksworld.data.FreeBook,
        fraction: Float,
    ) {
        viewModelScope.launch {
            val book = dao.books().first().firstOrNull {
                it.title.trim().equals(freeBook.title.trim(), ignoreCase = true) &&
                    it.author?.trim().equals(freeBook.author.trim(), ignoreCase = true)
            } ?: return@launch
            val page = (fraction.coerceIn(0f, 1f) * book.pageCount).toInt()
            if (page > book.currentPage) {
                dao.updateBook(
                    book.copy(
                        currentPage = page,
                        shelf = if (book.shelf == BookStatus.WANT_TO_READ.name) null else book.shelf,
                    ),
                )
            }
        }
    }

    fun deleteBook(bookId: Long) {
        viewModelScope.launch {
            val book = dao.bookOnce(bookId)
            app.covers.delete(book?.coverInternalPath)
            dao.deleteBook(bookId)
        }
    }
}
