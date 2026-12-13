package com.midroid5g.booksworld

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.BooksWorldRoot
import com.midroid5g.booksworld.ui.theme.BooksWorldTheme
import androidx.lifecycle.lifecycleScope
import com.midroid5g.booksworld.widget.ReadingWidgetUpdater
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageContext.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { ReadingWidgetUpdater.update(this@MainActivity) }
        setContent {
            val settings by viewModel.settings.collectAsState()
            LaunchedEffect(Unit) {
                viewModel.languageRefresh.drop(1).collect { recreate() }
            }
            BooksWorldTheme(settings.theme) {
                BooksWorldRoot(viewModel)
            }
        }
    }
}
