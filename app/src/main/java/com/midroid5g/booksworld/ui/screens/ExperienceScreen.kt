package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.EmptyState

@Composable
fun ExperienceScreen(
    viewModel: AppViewModel,
    onOpenBook: (Long) -> Unit,
    onOpenQuotes: () -> Unit,
) {
    val books by viewModel.books.collectAsState()
    val quotes by viewModel.quotes.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedButton(
            onClick = onOpenQuotes,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Icon(
                painterResource(R.drawable.ic_format_quote),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.quotes_all),
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        if (books.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.experience_title),
                body = stringResource(R.string.experience_empty),
            )
        } else {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(books, key = { it.id }) { book ->
                    val quoteCount = quotes.count { it.bookId == book.id }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBook(book.id) },
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val rating = book.overallRating ?: 0
                                for (star in 1..5) {
                                    Icon(
                                        painter = if (star <= rating) {
                                            rememberVectorPainter(Icons.Filled.Star)
                                        } else {
                                            painterResource(R.drawable.ic_star_outline)
                                        },
                                        contentDescription = null,
                                        tint = if (star <= rating) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        },
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Text(
                                    text = if (rating == 0) {
                                        stringResource(R.string.rating_none)
                                    } else {
                                        stringResource(R.string.rating_value, rating, 5)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
                            Text(
                                text = pluralStringResource(R.plurals.quotes_count, quoteCount, quoteCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
