package com.midroid5g.booksworld.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Book::class,
        BookCriterionRating::class,
        ReadingSession::class,
        Quote::class,
        Tag::class,
        BookTag::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class BooksDatabase : RoomDatabase() {

    abstract fun readingDao(): ReadingDao

    companion object {
        /** 1.2: explicit shelf column plus free-form tags. Additive only. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN shelf TEXT")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tags` " +
                        "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_tags_name` ON `tags` (`name`)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `book_tags` " +
                        "(`bookId` INTEGER NOT NULL, `tagId` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`bookId`, `tagId`), " +
                        "FOREIGN KEY(`bookId`) REFERENCES `books`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                        "FOREIGN KEY(`tagId`) REFERENCES `tags`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE )",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_book_tags_bookId` " +
                        "ON `book_tags` (`bookId`)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_book_tags_tagId` " +
                        "ON `book_tags` (`tagId`)",
                )
            }
        }

        fun build(context: Context): BooksDatabase =
            Room.databaseBuilder(context, BooksDatabase::class.java, "books-world.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
