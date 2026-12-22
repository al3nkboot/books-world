package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.domain.BookStatus
import com.midroid5g.booksworld.domain.LibrarySort
import com.midroid5g.booksworld.domain.LibrarySorter
import com.midroid5g.booksworld.domain.progressPercent
import com.midroid5g.booksworld.domain.status
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.CoverImage
import com.midroid5g.booksworld.ui.components.EmptyState

@Composable
fun LibraryScreen(
    viewModel: AppViewModel,
    onAddBook: () -> Unit,
    onOpenBook: (Long) -> Unit,
    onOpenFreeBooks: () -> Unit,
) {
    val books by viewModel.books.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val bookTags by viewModel.bookTags.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<BookStatus?>(null) }
    var tagFilter by remember { mutableStateOf<Long?>(null) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    val filtered = LibrarySorter.sort(books, sessions, settings.librarySort).filter { book ->
        val text = query.trim()
        (text.isEmpty() || book.title.contains(text, ignoreCase = true) ||
            book.author?.contains(text, ignoreCase = true) == true) &&
            (statusFilter == null || book.status() == statusFilter) &&
            (tagFilter == null || bookTags.any { it.bookId == book.id && it.tagId == tagFilter })
    }
    val tagsByBook = bookTags.groupBy({ it.bookId }, { link ->
        tags.firstOrNull { it.id == link.tagId }?.name
    }).mapValues { entry -> entry.value.filterNotNull() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedButton(
                onClick = onOpenFreeBooks,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_book),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.free_books_title))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.library_search_hint)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Box {
                    OutlinedButton(
                        onClick = { sortMenuOpen = true },
                        modifier = Modifier.widthIn(max = 140.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = stringResource(R.string.library_sort),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(settings.librarySort.labelRes()),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                    ) {
                        LibrarySort.entries.forEach { sort ->
                            DropdownMenuItem(
                                text = { Text(stringResource(sort.labelRes())) },
                                onClick = {
                                    sortMenuOpen = false
                                    viewModel.saveSettings(
                                        settings.copy(librarySort = sort),
                                    )
                                },
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = {
                        Text(
                            stringResource(R.string.action_all) +
                                " (${books.size})",
                        )
                    },
                )
                BookStatus.entries.forEach { status ->
                    FilterChip(
                        selected = statusFilter == status,
                        onClick = { statusFilter = if (statusFilter == status) null else status },
                        label = {
                            Text(
                                stringResource(status.labelRes()) +
                                    " (${books.count { it.status() == status }})",
                            )
                        },
                    )
                }
            }
            if (tags.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tags.forEach { tag ->
                        FilterChip(
                            selected = tagFilter == tag.id,
                            onClick = { tagFilter = if (tagFilter == tag.id) null else tag.id },
                            label = { Text(tag.name) },
                        )
                    }
                }
            }

            when {
                books.isEmpty() -> EmptyState(
                    title = stringResource(R.string.library_empty_title),
                    body = stringResource(R.string.library_empty_body),
                )
                filtered.isEmpty() -> EmptyState(
                    title = stringResource(R.string.library_no_results),
                    body = stringResource(R.string.library_search_hint),
                )
                else -> LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.id }) { book ->
                        BookRow(book = book, tags = tagsByBook[book.id].orEmpty(), onClick = { onOpenBook(book.id) })
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddBook,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.book_add_title))
        }
    }
}

@Composable
private fun BookRow(book: Book, tags: List<String>, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoverImage(
                path = book.coverInternalPath,
                contentDescription = null,
                modifier = Modifier
                    .size(width = 52.dp, height = 74.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!book.author.isNullOrBlank()) {
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.book_pages_progress,
                            book.pageCount,
                            book.currentPage,
                            book.pageCount,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.book_progress_percent, book.progressPercent()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LinearProgressIndicator(
                    progress = { book.progressPercent() / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
                Text(
                    text = stringResource(book.status().labelRes()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (tags.isNotEmpty()) {
                    Text(
                        text = tags.joinToString(" · "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

fun LibrarySort.labelRes(): Int = when (this) {
    LibrarySort.RECENTLY_ADDED -> R.string.sort_recently_added
    LibrarySort.RECENTLY_READ -> R.string.sort_recently_read
    LibrarySort.TITLE -> R.string.sort_title
    LibrarySort.AUTHOR -> R.string.sort_author
    LibrarySort.PROGRESS -> R.string.sort_progress
    LibrarySort.RATING -> R.string.sort_rating
}

fun BookStatus.labelRes(): Int = when (this) {
    BookStatus.NEW -> R.string.book_status_new
    BookStatus.READING -> R.string.book_status_reading
    BookStatus.FINISHED -> R.string.book_status_finished
    BookStatus.WANT_TO_READ -> R.string.book_status_want_to_read
    BookStatus.ABANDONED -> R.string.book_status_abandoned
}
