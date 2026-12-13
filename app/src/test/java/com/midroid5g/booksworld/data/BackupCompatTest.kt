package com.midroid5g.booksworld.data

import com.midroid5g.booksworld.domain.AppLanguage
import com.midroid5g.booksworld.domain.LibrarySort
import com.midroid5g.booksworld.domain.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Backups written by 1.0.2 must still restore in 1.1.0. */
class BackupCompatTest {

    @Test
    fun backupWithoutSortAndLanguageFieldsRestoresWithDefaults() {
        // Exactly the settings shape 1.0.2 wrote: no librarySort/language.
        val json = """
            {
              "backupVersion": 1,
              "settings": {
                "targetPages": 25,
                "restDaysPerMonth": 2,
                "theme": "DARK",
                "calendar": "HIJRI",
                "reminderEnabled": true,
                "reminderHour": 7,
                "reminderMinute": 30
              },
              "books": [],
              "sessions": [],
              "quotes": [],
              "criteria": []
            }
        """.trimIndent()
        val decoded = BackupCodec.decode(json)
        assertNotNull(decoded)
        decoded!!
        assertTrue(BackupValidator.validate(decoded))
        val settings = BackupMapper.toSettings(decoded.settings)
        assertEquals(25, settings.targetPages)
        assertEquals(LibrarySort.RECENTLY_ADDED, settings.librarySort)
        assertEquals(AppLanguage.SYSTEM, settings.language)
    }

    @Test
    fun sortAndLanguageSurviveRoundTrip() {
        val settings = Settings(
            librarySort = LibrarySort.RECENTLY_READ,
            language = AppLanguage.ARABIC,
        )
        val payload = BackupPayload(settings = BackupMapper.toBackup(settings))
        val decoded = BackupCodec.decode(BackupCodec.encode(payload))
        assertNotNull(decoded)
        assertEquals(settings, BackupMapper.toSettings(decoded!!.settings))
    }

    @Test
    fun version1BackupRestoresWithEmptyTagsAndNoShelf() {
        val json = """
            {
              "backupVersion": 1,
              "settings": {"targetPages": 20},
              "books": [{"id": 1, "title": "Old", "pageCount": 100, "currentPage": 5}],
              "sessions": [], "quotes": [], "criteria": []
            }
        """.trimIndent()
        val decoded = BackupCodec.decode(json)
        assertNotNull(decoded)
        decoded!!
        assertTrue(BackupValidator.validate(decoded))
        assertEquals(emptyList<BackupTag>(), decoded.tags)
        assertEquals(null, decoded.books.single().shelf)
    }

    @Test
    fun version2TagsShelfRoundTrip() {
        val payload = BackupPayload(
            settings = BackupMapper.toBackup(Settings()),
            books = listOf(
                BackupBook(id = 1, title = "A", pageCount = 100, shelf = "ABANDONED"),
            ),
            tags = listOf(BackupTag(7, "روايات")),
            bookTags = listOf(BackupBookTag(1, 7)),
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(payload))
        assertNotNull(decoded)
        decoded!!
        assertEquals(2, decoded.backupVersion)
        assertTrue(BackupValidator.validate(decoded))
        assertEquals(payload, decoded)
        assertEquals("ABANDONED", BackupMapper.toBook(decoded.books.single(), null).shelf)
    }

    @Test
    fun unknownSortAndLanguageValuesFallBackToDefaults() {
        val backup = BackupSettings(librarySort = "SIDEWAYS", language = "KLINGON")
        val settings = BackupMapper.toSettings(backup)
        assertEquals(LibrarySort.RECENTLY_ADDED, settings.librarySort)
        assertEquals(AppLanguage.SYSTEM, settings.language)
    }
}
