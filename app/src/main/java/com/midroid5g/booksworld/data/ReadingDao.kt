package com.midroid5g.booksworld.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {

    @Query("SELECT * FROM books ORDER BY addedAt DESC")
    fun books(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun book(id: Long): Flow<Book?>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun bookOnce(id: Long): Book?

    @Query("SELECT * FROM books")
    suspend fun allBooksOnce(): List<Book>

    @Insert
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Query("UPDATE books SET coverInternalPath = :path WHERE id = :id")
    suspend fun updateCoverPath(id: Long, path: String?)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteBook(id: Long)

    @Query("SELECT * FROM sessions ORDER BY readOn DESC, createdAt DESC")
    fun sessions(): Flow<List<ReadingSession>>

    @Query("SELECT * FROM sessions WHERE bookId = :bookId ORDER BY readOn DESC, createdAt DESC")
    fun sessionsFor(bookId: Long): Flow<List<ReadingSession>>

    @Query("SELECT * FROM sessions")
    suspend fun allSessionsOnce(): List<ReadingSession>

    @Query("SELECT * FROM sessions WHERE bookId = :bookId ORDER BY readOn ASC, createdAt ASC")
    suspend fun sessionsForBookOnce(bookId: Long): List<ReadingSession>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun sessionOnce(id: Long): ReadingSession?

    @Insert
    suspend fun insertSession(session: ReadingSession): Long

    @Update
    suspend fun updateSession(session: ReadingSession)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSession(id: Long): Int

    @Query("DELETE FROM sessions WHERE bookId = :bookId")
    suspend fun deleteSessionsFor(bookId: Long)

    @Query("SELECT COALESCE(SUM(pagesRead), 0) FROM sessions WHERE readOn = :epochDay")
    suspend fun pagesReadOn(epochDay: Long): Int

    @Query(
        "SELECT books.title FROM sessions " +
            "JOIN books ON books.id = sessions.bookId " +
            "WHERE books.currentPage < books.pageCount " +
            "ORDER BY sessions.readOn DESC, sessions.createdAt DESC LIMIT 1",
    )
    suspend fun mostRecentUnfinishedBookTitle(): String?

    @Query("SELECT * FROM quotes ORDER BY createdAt DESC")
    fun quotes(): Flow<List<Quote>>

    @Query("SELECT * FROM quotes WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun quotesFor(bookId: Long): Flow<List<Quote>>

    @Query("SELECT * FROM quotes")
    suspend fun allQuotesOnce(): List<Quote>

    @Insert
    suspend fun insertQuote(quote: Quote): Long

    @Query("DELETE FROM quotes WHERE id = :id")
    suspend fun deleteQuote(id: Long)

    @Query("SELECT * FROM criterion_ratings")
    fun criterionRatings(): Flow<List<BookCriterionRating>>

    @Query("SELECT * FROM criterion_ratings WHERE bookId = :bookId")
    fun criterionRatingsFor(bookId: Long): Flow<List<BookCriterionRating>>

    @Query("SELECT * FROM criterion_ratings")
    suspend fun allCriterionRatingsOnce(): List<BookCriterionRating>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCriterionRating(rating: BookCriterionRating)

    @Query("DELETE FROM criterion_ratings WHERE bookId = :bookId AND criterionKey = :key")
    suspend fun deleteCriterionRating(bookId: Long, key: String)

    @Query("DELETE FROM criterion_ratings")
    suspend fun clearCriterionRatings()

    @Query("DELETE FROM quotes")
    suspend fun clearQuotes()

    @Query("DELETE FROM sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM books")
    suspend fun clearBooks()
}
