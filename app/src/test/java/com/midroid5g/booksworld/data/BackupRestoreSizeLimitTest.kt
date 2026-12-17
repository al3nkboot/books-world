package com.midroid5g.booksworld.data

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Restore must refuse files larger than the cap instead of loading them whole (OOM). */
class BackupRestoreSizeLimitTest {

    private val content = "abcde".toByteArray(Charsets.UTF_8)

    @Test
    fun fileWithinCapIsReadWhole() {
        val text = BackupRepository.readBackupText(ByteArrayInputStream(content), maxBytes = 10)
        assertEquals("abcde", text)
    }

    @Test
    fun fileAtExactCapIsReadWhole() {
        val text = BackupRepository.readBackupText(ByteArrayInputStream(content), maxBytes = 5)
        assertEquals("abcde", text)
    }

    @Test
    fun fileLargerThanCapIsRefused() {
        val text = BackupRepository.readBackupText(ByteArrayInputStream(content), maxBytes = 4)
        assertNull(text)
    }

    @Test
    fun zeroOrNegativeCapIsRefused() {
        assertNull(BackupRepository.readBackupText(ByteArrayInputStream(content), maxBytes = 0))
    }
}
