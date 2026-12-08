package com.midroid5g.booksworld.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Book::class, BookCriterionRating::class, ReadingSession::class, Quote::class],
    version = 1,
    exportSchema = true,
)
abstract class BooksDatabase : RoomDatabase() {

    abstract fun readingDao(): ReadingDao

    companion object {
        fun build(context: Context): BooksDatabase =
            Room.databaseBuilder(context, BooksDatabase::class.java, "books-world.db").build()
    }
}
