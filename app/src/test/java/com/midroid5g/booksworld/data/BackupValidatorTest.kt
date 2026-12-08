package com.midroid5g.booksworld.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupValidatorTest {

    private fun validPayload() = BackupPayload(
        settings = BackupSettings(targetPages = 20),
        books = listOf(
            BackupBook(
                id = 1,
                title = "كتاب",
                pageCount = 100,
                currentPage = 10,
            ),
        ),
        sessions = listOf(
            BackupSession(id = 1, bookId = 1, pagesRead = 10, readOn = 1),
        ),
        quotes = listOf(
            BackupQuote(id = 1, bookId = 1, text = "اقتباس"),
        ),
        criteria = listOf(
            BackupCriterion(bookId = 1, key = "style", stars = 4),
        ),
    )

    @Test
    fun validPayloadPasses() {
        assertTrue(BackupValidator.validate(validPayload()))
    }

    @Test
    fun rejectsTargetPagesZero() {
        val payload = validPayload().copy(settings = BackupSettings(targetPages = 0))
        assertFalse(BackupValidator.validate(payload))
    }

    @Test
    fun rejectsDuplicateBookIds() {
        val book = validPayload().books.single()
        val payload = validPayload().copy(books = listOf(book, book))
        assertFalse(BackupValidator.validate(payload))
    }

    @Test
    fun rejectsSessionWithUnknownBookId() {
        val session = validPayload().sessions.single().copy(bookId = 99)
        val payload = validPayload().copy(sessions = listOf(session))
        assertFalse(BackupValidator.validate(payload))
    }

    @Test
    fun rejectsWrongBackupVersion() {
        val payload = validPayload().copy(backupVersion = 2)
        assertFalse(BackupValidator.validate(payload))
    }
}
