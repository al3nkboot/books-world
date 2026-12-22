package com.midroid5g.booksworld.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.data.FreeBook
import com.midroid5g.booksworld.data.FreeBookCatalog
import com.midroid5g.booksworld.data.FreeBookCategory
import com.midroid5g.booksworld.data.FreeBookLanguage
import com.midroid5g.booksworld.ui.AppViewModel

/**
 * «كتب مجانية»: a hand-picked, licence-verified catalogue (25 Arabic from
 * Hindawi, 25 English from Standard Ebooks) grouped by category. A book is
 * downloaded only when the user asks (allowlisted hosts, see FreeBookFiles)
 * and read inside the app; «أضف لمكتبتي» creates a local library entry.
 */
@Composable
fun FreeBooksScreen(viewModel: AppViewModel, onRead: (FreeBook) -> Unit = {}) {
    val library by viewModel.books.collectAsState()
    val downloads by viewModel.freeBookDownloads.collectAsState()
    val filesVersion by viewModel.freeBookFilesVersion.collectAsState()
    var language by remember { mutableStateOf<FreeBookLanguage?>(null) }
    var category by remember { mutableStateOf<FreeBookCategory?>(null) }

    val visible = FreeBookCatalog.books.filter { book ->
        (language == null || book.language == language) &&
            (category == null || book.category == category)
    }
    val grouped = visible.groupBy { it.category }
    val inLibrary = remember(library) {
        library.map { it.title.trim().lowercase() to it.author?.trim()?.lowercase() }.toSet()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.free_books_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = language == null,
                onClick = { language = null },
                label = { Text(stringResource(R.string.action_all) + " (${FreeBookCatalog.books.size})") },
            )
            FreeBookLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = language == lang,
                    onClick = { language = if (language == lang) null else lang },
                    label = {
                        Text(
                            stringResource(lang.labelRes()) +
                                " (${FreeBookCatalog.books.count { it.language == lang }})",
                        )
                    },
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = category == null,
                onClick = { category = null },
                label = { Text(stringResource(R.string.free_books_all_categories)) },
            )
            FreeBookCategory.entries
                .filter { cat -> FreeBookCatalog.books.any { it.category == cat } }
                .forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = if (category == cat) null else cat },
                        label = { Text(stringResource(cat.labelRes())) },
                    )
                }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            grouped.forEach { (cat, books) ->
                item(key = "header-${cat.name}") {
                    Text(
                        text = stringResource(cat.labelRes()) + " (${books.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(books, key = { it.url }) { book ->
                    FreeBookCard(
                        book = book,
                        alreadyInLibrary = (book.title.trim().lowercase() to
                            book.author.trim().lowercase()) in inLibrary,
                        onAdd = { viewModel.addFreeBook(book) },
                        downloaded = remember(filesVersion, book.url) {
                            viewModel.isFreeBookDownloaded(book)
                        },
                        downloadProgress = downloads[book.url],
                        onRead = {
                            if (viewModel.isFreeBookDownloaded(book)) {
                                onRead(book)
                            } else {
                                viewModel.downloadFreeBook(book) { onRead(book) }
                            }
                        },
                        onDeleteDownload = { viewModel.deleteFreeBookFile(book) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun FreeBookCard(
    book: FreeBook,
    alreadyInLibrary: Boolean,
    onAdd: () -> Unit,
    downloaded: Boolean = false,
    downloadProgress: Float? = null,
    onRead: () -> Unit = {},
    onDeleteDownload: () -> Unit = {},
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            // No cover download (the app is offline): a tinted spine with the
            // title's first letter stands in, in the واحة عُمانية palette.
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 76.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(book.category.tint()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = book.title.trim().firstOrNull()?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.free_books_source_license,
                        book.source,
                        book.license,
                    ) + if (book.pages > 0) {
                        " · " + stringResource(R.string.free_books_pages, book.pages)
                    } else {
                        ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                if (downloadProgress != null) {
                    if (downloadProgress >= 0f) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        text = stringResource(R.string.free_books_downloading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRead,
                        enabled = downloadProgress == null,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            stringResource(
                                if (downloaded) {
                                    R.string.free_books_read
                                } else {
                                    R.string.free_books_download_read
                                },
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    OutlinedButton(
                        onClick = onAdd,
                        enabled = !alreadyInLibrary,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            stringResource(
                                if (alreadyInLibrary) {
                                    R.string.free_books_in_library
                                } else {
                                    R.string.free_books_add
                                },
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            // Only catalogue URLs (https, hindawi.org /
                            // standardebooks.org) ever reach this intent;
                            // the catalogue test pins the allowlist.
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(book.url)),
                            )
                        },
                    ) {
                        Text(stringResource(R.string.free_books_open), maxLines = 1, softWrap = false)
                    }
                    if (downloaded) {
                        TextButton(onClick = onDeleteDownload) {
                            Text(
                                stringResource(R.string.free_books_delete_download),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun FreeBookLanguage.labelRes(): Int = when (this) {
    FreeBookLanguage.ARABIC -> R.string.free_books_arabic
    FreeBookLanguage.ENGLISH -> R.string.free_books_english
}

private fun FreeBookCategory.labelRes(): Int = when (this) {
    FreeBookCategory.NOVEL -> R.string.free_cat_novel
    FreeBookCategory.HISTORY -> R.string.free_cat_history
    FreeBookCategory.LITERATURE -> R.string.free_cat_literature
    FreeBookCategory.PHILOSOPHY -> R.string.free_cat_philosophy
    FreeBookCategory.SCIENCE -> R.string.free_cat_science
    FreeBookCategory.BIOGRAPHY -> R.string.free_cat_biography
    FreeBookCategory.RELIGION -> R.string.free_cat_religion
    FreeBookCategory.CHILDREN -> R.string.free_cat_children
    FreeBookCategory.MYSTERY -> R.string.free_cat_mystery
    FreeBookCategory.SCIFI -> R.string.free_cat_scifi
}

/** Category spine tints from the واحة عُمانية family (identity 2026-12-22). */
private fun FreeBookCategory.tint(): Color = when (this) {
    FreeBookCategory.NOVEL -> Color(0xFF0E7C86)
    FreeBookCategory.HISTORY -> Color(0xFFA9701C)
    FreeBookCategory.LITERATURE -> Color(0xFF8E3B63)
    FreeBookCategory.PHILOSOPHY -> Color(0xFF5B5BD6)
    FreeBookCategory.SCIENCE -> Color(0xFF2563A8)
    FreeBookCategory.BIOGRAPHY -> Color(0xFF1B7A4D)
    FreeBookCategory.RELIGION -> Color(0xFFB7791F)
    FreeBookCategory.CHILDREN -> Color(0xFFC0563B)
    FreeBookCategory.MYSTERY -> Color(0xFF4A4E69)
    FreeBookCategory.SCIFI -> Color(0xFF2A6F6F)
}
