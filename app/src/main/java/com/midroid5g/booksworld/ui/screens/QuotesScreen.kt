package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.EmptyState
import com.midroid5g.booksworld.ui.components.formatNumber

@Composable
fun QuotesScreen(viewModel: AppViewModel) {
    val quotes by viewModel.quotes.collectAsState()
    val books by viewModel.books.collectAsState()
    val titles = books.associate { it.id to it.title }

    if (quotes.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.quotes_title),
            body = stringResource(R.string.quotes_empty),
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(quotes, key = { it.id }) { quote ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(text = quote.text, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = buildString {
                            append(titles[quote.bookId].orEmpty())
                            quote.pageNumber?.let { append(" — ").append(formatNumber(it)) }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
