package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.EmptyState
import com.midroid5g.booksworld.ui.components.ProgressRing
import java.time.LocalDate

@Composable
fun HomeScreen(viewModel: AppViewModel) {
    val settings by viewModel.settings.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val books by viewModel.books.collectAsState()
    val today = LocalDate.now()
    val todayPages = sessions.filter { it.readOn == today.toEpochDay() }.sumOf { it.pagesRead }
    val progress = if (settings.targetPages > 0) todayPages / settings.targetPages.toFloat() else 0f

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProgressRing(progress = progress, modifier = Modifier.size(220.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.home_progress_label, todayPages, settings.targetPages),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.home_today),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (books.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.library_empty_title),
                body = stringResource(R.string.home_no_active_book),
            )
        }
    }
}
