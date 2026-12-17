package com.midroid5g.booksworld.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.InputStream

/** One JSON file, chosen by the user through the system picker. Covers travel as base64. */
class BackupRepository(
    private val context: Context,
    private val database: BooksDatabase,
    private val covers: CoverStore,
    private val settings: SettingsRepository,
) {

    private val dao = database.readingDao()

    companion object {
        /** Backups carry covers as base64 (a 32MB cover is ~43MB encoded), so keep the cap wide. */
        const val MAX_BACKUP_BYTES = 256 * 1024 * 1024

        /** Reads at most [maxBytes] bytes; returns null once the cap is crossed, instead of loading the whole file. */
        internal fun readBackupText(input: InputStream, maxBytes: Int = MAX_BACKUP_BYTES): String? =
            CoverDecoding.readLimited(input, maxBytes)?.decodeToString()
    }

    suspend fun export(uri: Uri): Boolean {
        return try {
            val payload = withContext(Dispatchers.IO) {
                BackupPayload(
                    settings = BackupMapper.toBackup(settings.flow.first()),
                    books = dao.allBooksOnce().map {
                        BackupMapper.toBackup(it, covers.read(it.coverInternalPath))
                    },
                    sessions = dao.allSessionsOnce().map(BackupMapper::toBackup),
                    quotes = dao.allQuotesOnce().map(BackupMapper::toBackup),
                    criteria = dao.allCriterionRatingsOnce().map(BackupMapper::toBackup),
                    tags = dao.allTagsOnce().map(BackupMapper::toBackup),
                    bookTags = dao.allBookTagsOnce().map(BackupMapper::toBackup),
                )
            }
            val text = BackupCodec.encode(payload)
            val written = withContext(Dispatchers.IO) {
                val out = context.contentResolver.openOutputStream(uri) ?: return@withContext false
                out.use { it.write(text.toByteArray()) }
                true
            }
            written
        } catch (error: Exception) {
            false
        }
    }

    suspend fun import(uri: Uri, maxBytes: Int = MAX_BACKUP_BYTES): Boolean {
        val text = try {
            withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { readBackupText(it, maxBytes) }
            }
        } catch (error: Exception) {
            null
        } ?: return false

        val payload = BackupCodec.decode(text) ?: return false
        if (!BackupValidator.validate(payload)) return false

        val coverBytes = payload.books.associate { it.id to BackupMapper.coverBytes(it) }

        return try {
            withContext(Dispatchers.IO) {
                database.withTransaction {
                    dao.clearBookTags()
                    dao.clearTags()
                    dao.clearCriterionRatings()
                    dao.clearQuotes()
                    dao.clearSessions()
                    dao.clearBooks()
                    payload.books.forEach { book ->
                        dao.insertBook(BackupMapper.toBook(book, null))
                    }
                    payload.sessions.forEach { dao.insertSession(BackupMapper.toSession(it)) }
                    payload.quotes.forEach { dao.insertQuote(BackupMapper.toQuote(it)) }
                    payload.criteria.forEach { dao.insertCriterionRating(BackupMapper.toRating(it)) }
                    payload.tags.forEach { dao.insertTag(BackupMapper.toTag(it)) }
                    payload.bookTags.forEach { dao.insertBookTag(BackupMapper.toBookTag(it)) }
                }
                covers.clearAll()
                coverBytes.forEach { (id, bytes) ->
                    if (bytes != null) {
                        val path = covers.save(id, bytes)
                        if (path != null) dao.updateCoverPath(id, path)
                    }
                }
            }
            settings.save(BackupMapper.toSettings(payload.settings))
            true
        } catch (error: Exception) {
            false
        }
    }
}
