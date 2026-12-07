package com.midroid5g.booksworld.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.midroid5g.booksworld.BooksWorldApp
import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.BookCriterionRating
import com.midroid5g.booksworld.data.Quote
import com.midroid5g.booksworld.data.ReadingSession
import com.midroid5g.booksworld.domain.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as BooksWorldApp
    private val dao = app.database.readingDao()

    val settings: StateFlow<Settings> =
        app.settings.flow.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    val books: StateFlow<List<Book>> =
        dao.books().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val sessions: StateFlow<List<ReadingSession>> =
        dao.sessions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val quotes: StateFlow<List<Quote>> =
        dao.quotes().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val criteria: StateFlow<List<BookCriterionRating>> =
        dao.criterionRatings().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** One-shot message for snackbars. */
    val message = MutableStateFlow<Int?>(null)

    fun clearMessage() {
        message.value = null
    }

    fun saveSettings(settings: Settings) {
        viewModelScope.launch { app.settings.save(settings) }
    }
}
