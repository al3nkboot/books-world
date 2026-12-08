package com.midroid5g.booksworld.data

import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.Settings
import com.midroid5g.booksworld.domain.ThemeMode
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BackupRoundTripTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun exportedBackupRestoresTheSameData() {
        val coverBytes = ByteArray(512) { (it % 251).toByte() }
        val book = Book(
            id = 7,
            title = "كتاب تجريبي",
            author = "مؤلف",
            pageCount = 300,
            currentPage = 120,
            coverInternalPath = "covers/7.jpg",
            addedAt = 1_766_000_000_000,
            finishedAt = null,
            overallRating = 4,
        )
        val session = ReadingSession(
            id = 11,
            bookId = 7,
            pagesRead = 15,
            readOn = 20_700,
            createdAt = 1_766_000_100_000,
        )
        val quote = Quote(
            id = 3,
            bookId = 7,
            text = "اقتباس محفوظ",
            pageNumber = 42,
            createdAt = 1_766_000_200_000,
        )
        val criterion = BookCriterionRating(bookId = 7, criterionKey = "style", stars = 5)
        val settings = Settings(
            targetPages = 25,
            restDaysPerMonth = 2,
            theme = ThemeMode.DARK,
            calendar = CalendarType.HIJRI,
            reminderEnabled = true,
            reminderHour = 7,
            reminderMinute = 30,
        )

        val payload = BackupPayload(
            settings = BackupMapper.toBackup(settings),
            books = listOf(BackupMapper.toBackup(book, coverBytes)),
            sessions = listOf(BackupMapper.toBackup(session)),
            quotes = listOf(BackupMapper.toBackup(quote)),
            criteria = listOf(BackupMapper.toBackup(criterion)),
        )

        val json = BackupCodec.encode(payload)
        val decoded = BackupCodec.decode(json)
        assertNotNull(decoded)
        decoded!!

        assertEquals(1, decoded.backupVersion)
        assertEquals(payload, decoded)
        assertEquals(settings, BackupMapper.toSettings(decoded.settings))

        val decodedBook = decoded.books.single()
        val restored = BackupMapper.toBook(decodedBook, "covers/7.jpg")
        assertEquals(book, restored)

        val restoredBytes = BackupMapper.coverBytes(decodedBook)
        assertNotNull(restoredBytes)
        val coverFile = File(temp.newFolder("covers"), "7.jpg")
        coverFile.writeBytes(restoredBytes!!)
        assertArrayEquals(coverBytes, coverFile.readBytes())

        assertEquals(session, BackupMapper.toSession(decoded.sessions.single()))
        assertEquals(quote, BackupMapper.toQuote(decoded.quotes.single()))
        assertEquals(criterion, BackupMapper.toRating(decoded.criteria.single()))
    }

    @Test
    fun unknownOrBrokenFilesAreRejected() {
        assertEquals(null, BackupCodec.decode("not json at all"))
        assertEquals(
            null,
            BackupCodec.decode("""{"backupVersion":99,"settings":{"targetPages":20}}"""),
        )
    }
}
