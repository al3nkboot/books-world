package com.midroid5g.booksworld.domain

import com.midroid5g.booksworld.data.Book

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class CalendarType { GREGORIAN, HIJRI }

/** In-app language choice. [tag] is null when following the system. */
enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    ARABIC("ar"),
    ENGLISH("en"),
}

enum class BookStatus { NEW, READING, FINISHED, WANT_TO_READ, ABANDONED }

data class Settings(
    val targetPages: Int = 20,
    val restDaysPerMonth: Int = 4,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val calendar: CalendarType = CalendarType.GREGORIAN,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val librarySort: LibrarySort = LibrarySort.RECENTLY_ADDED,
    val language: AppLanguage = AppLanguage.SYSTEM,
)

fun Book.status(): BookStatus = when (shelf) {
    // An explicitly chosen shelf wins over the progress-derived status.
    BookStatus.WANT_TO_READ.name -> BookStatus.WANT_TO_READ
    BookStatus.ABANDONED.name -> BookStatus.ABANDONED
    else -> when {
        currentPage <= 0 -> BookStatus.NEW
        currentPage >= pageCount -> BookStatus.FINISHED
        else -> BookStatus.READING
    }
}

fun Book.progressPercent(): Int =
    if (pageCount <= 0) 0 else (currentPage.coerceAtMost(pageCount) * 100 / pageCount)

fun Book.remainingPages(): Int = (pageCount - currentPage).coerceAtLeast(0)
