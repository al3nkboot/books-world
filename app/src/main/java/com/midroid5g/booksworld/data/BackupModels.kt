package com.midroid5g.booksworld.data

import com.midroid5g.booksworld.domain.AppLanguage
import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.LibrarySort
import com.midroid5g.booksworld.domain.Settings
import com.midroid5g.booksworld.domain.ThemeMode
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Base64

@Serializable
data class BackupPayload(
    val backupVersion: Int = 1,
    val settings: BackupSettings,
    val books: List<BackupBook> = emptyList(),
    val sessions: List<BackupSession> = emptyList(),
    val quotes: List<BackupQuote> = emptyList(),
    val criteria: List<BackupCriterion> = emptyList(),
)

@Serializable
data class BackupSettings(
    val targetPages: Int = 20,
    val restDaysPerMonth: Int = 4,
    val theme: String = ThemeMode.SYSTEM.name,
    val calendar: String = CalendarType.GREGORIAN.name,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    // Added in 1.1.0 as optional fields with defaults, so backups written
    // by 1.0.2 (which lack them) still restore and backupVersion stays 1.
    val librarySort: String = LibrarySort.RECENTLY_ADDED.name,
    val language: String = AppLanguage.SYSTEM.name,
)

@Serializable
data class BackupBook(
    val id: Long,
    val title: String,
    val author: String? = null,
    val pageCount: Int,
    val currentPage: Int = 0,
    val addedAt: Long = 0,
    val finishedAt: Long? = null,
    val overallRating: Int? = null,
    val coverBase64: String? = null,
)

@Serializable
data class BackupSession(
    val id: Long,
    val bookId: Long,
    val pagesRead: Int,
    val readOn: Long,
    val createdAt: Long = 0,
)

@Serializable
data class BackupQuote(
    val id: Long,
    val bookId: Long,
    val text: String,
    val pageNumber: Int? = null,
    val createdAt: Long = 0,
)

@Serializable
data class BackupCriterion(
    val bookId: Long,
    val key: String,
    val stars: Int,
)

object BackupValidator {

    fun validate(payload: BackupPayload): Boolean {
        if (payload.backupVersion != 1) return false
        if (payload.settings.targetPages <= 0) return false

        val bookIds = payload.books.map { it.id }
        if (bookIds.distinct().size != bookIds.size) return false
        val knownBooks = bookIds.toSet()

        if (payload.sessions.map { it.id }.distinct().size != payload.sessions.size) return false
        if (payload.quotes.map { it.id }.distinct().size != payload.quotes.size) return false
        if (payload.criteria.map { it.bookId to it.key }.distinct().size != payload.criteria.size) {
            return false
        }

        if (payload.books.any {
                it.pageCount <= 0 || it.currentPage < 0 || it.currentPage > it.pageCount
            }
        ) {
            return false
        }
        if (payload.books.any { book ->
                book.coverBase64 != null &&
                    runCatching { BackupMapper.coverBytes(book) }.getOrNull() == null
            }
        ) {
            return false
        }

        if (payload.sessions.any { it.bookId !in knownBooks || it.pagesRead < 0 }) return false
        if (payload.quotes.any { it.bookId !in knownBooks }) return false
        if (payload.criteria.any { it.bookId !in knownBooks || it.stars !in 0..5 }) return false

        return true
    }
}

object BackupCodec {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: BackupPayload): String = json.encodeToString(payload)

    fun decode(text: String): BackupPayload? =
        runCatching { json.decodeFromString<BackupPayload>(text) }
            .getOrNull()
            ?.takeIf { it.backupVersion == 1 }
}

object BackupMapper {

    fun toBackup(book: Book, coverBytes: ByteArray?): BackupBook = BackupBook(
        id = book.id,
        title = book.title,
        author = book.author,
        pageCount = book.pageCount,
        currentPage = book.currentPage,
        addedAt = book.addedAt,
        finishedAt = book.finishedAt,
        overallRating = book.overallRating,
        coverBase64 = coverBytes?.let { Base64.getEncoder().encodeToString(it) },
    )

    fun toBook(book: BackupBook, coverPath: String?): Book = Book(
        id = book.id,
        title = book.title,
        author = book.author,
        pageCount = book.pageCount,
        currentPage = book.currentPage,
        coverInternalPath = coverPath,
        addedAt = book.addedAt,
        finishedAt = book.finishedAt,
        overallRating = book.overallRating,
    )

    fun toBackup(session: ReadingSession): BackupSession = BackupSession(
        id = session.id,
        bookId = session.bookId,
        pagesRead = session.pagesRead,
        readOn = session.readOn,
        createdAt = session.createdAt,
    )

    fun toSession(session: BackupSession): ReadingSession = ReadingSession(
        id = session.id,
        bookId = session.bookId,
        pagesRead = session.pagesRead,
        readOn = session.readOn,
        createdAt = session.createdAt,
    )

    fun toBackup(quote: Quote): BackupQuote = BackupQuote(
        id = quote.id,
        bookId = quote.bookId,
        text = quote.text,
        pageNumber = quote.pageNumber,
        createdAt = quote.createdAt,
    )

    fun toQuote(quote: BackupQuote): Quote = Quote(
        id = quote.id,
        bookId = quote.bookId,
        text = quote.text,
        pageNumber = quote.pageNumber,
        createdAt = quote.createdAt,
    )

    fun toBackup(rating: BookCriterionRating): BackupCriterion =
        BackupCriterion(rating.bookId, rating.criterionKey, rating.stars)

    fun toRating(rating: BackupCriterion): BookCriterionRating =
        BookCriterionRating(rating.bookId, rating.key, rating.stars)

    fun toBackup(settings: Settings): BackupSettings = BackupSettings(
        targetPages = settings.targetPages,
        restDaysPerMonth = settings.restDaysPerMonth,
        theme = settings.theme.name,
        calendar = settings.calendar.name,
        reminderEnabled = settings.reminderEnabled,
        reminderHour = settings.reminderHour,
        reminderMinute = settings.reminderMinute,
        librarySort = settings.librarySort.name,
        language = settings.language.name,
    )

    fun toSettings(settings: BackupSettings): Settings = Settings(
        targetPages = settings.targetPages,
        restDaysPerMonth = settings.restDaysPerMonth,
        theme = runCatching { ThemeMode.valueOf(settings.theme) }.getOrDefault(ThemeMode.SYSTEM),
        calendar = runCatching { CalendarType.valueOf(settings.calendar) }
            .getOrDefault(CalendarType.GREGORIAN),
        reminderEnabled = settings.reminderEnabled,
        reminderHour = settings.reminderHour,
        reminderMinute = settings.reminderMinute,
        librarySort = runCatching { LibrarySort.valueOf(settings.librarySort) }
            .getOrDefault(LibrarySort.RECENTLY_ADDED),
        language = runCatching { AppLanguage.valueOf(settings.language) }
            .getOrDefault(AppLanguage.SYSTEM),
    )

    fun coverBytes(book: BackupBook): ByteArray? =
        book.coverBase64?.let { runCatching { Base64.getDecoder().decode(it) }.getOrNull() }
}
