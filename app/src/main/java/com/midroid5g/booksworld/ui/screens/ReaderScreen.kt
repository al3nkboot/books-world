package com.midroid5g.booksworld.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.data.EpubChapter
import com.midroid5g.booksworld.data.EpubReader
import com.midroid5g.booksworld.data.FreeBook
import com.midroid5g.booksworld.data.FreeBookFiles
import com.midroid5g.booksworld.ui.AppViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-app reader for a downloaded free book. EPUB is rendered as text
 * paragraphs (chapter navigation, adjustable font size); PDF pages are
 * rendered with the platform PdfRenderer. The position is saved per book
 * and, when the book is in the library, reflected in its progress.
 */
@Composable
fun ReaderScreen(viewModel: AppViewModel, book: FreeBook) {
    val context = LocalContext.current
    val file = remember(book.url) { FreeBookFiles.downloadedFile(context.filesDir, book) }
    if (file == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.reader_not_downloaded))
        }
        return
    }
    if (file.extension.equals("pdf", ignoreCase = true)) {
        PdfReader(viewModel, book, file)
    } else {
        EpubReaderScreen(viewModel, book, file)
    }
}

@Composable
private fun EpubReaderScreen(viewModel: AppViewModel, book: FreeBook, file: File) {
    val context = LocalContext.current
    var chapters by remember(file) { mutableStateOf<List<EpubChapter>?>(null) }
    var failed by remember(file) { mutableStateOf(false) }
    LaunchedEffect(file) {
        val result = withContext(Dispatchers.IO) { runCatching { EpubReader.read(file) } }
        chapters = result.getOrNull()
        failed = result.isFailure
    }
    val loaded = chapters
    when {
        failed -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text(stringResource(R.string.reader_failed))
        }
        loaded == null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> {
            val chapters = loaded
            val saved = remember(book.url) { FreeBookFiles.loadPosition(context.filesDir, book) }
            var chapterIndex by remember(book.url) {
                mutableIntStateOf(saved.first.coerceIn(0, chapters.lastIndex))
            }
            var fontSize by remember { mutableFloatStateOf(19f) }
            var tocOpen by remember { mutableStateOf(false) }
            val chapter = chapters[chapterIndex]
            val listState = rememberLazyListState(
                initialFirstVisibleItemIndex = if (chapterIndex == saved.first) {
                    saved.second.coerceIn(0, (chapter.paragraphs.size - 1).coerceAtLeast(0))
                } else {
                    0
                },
            )

            // Persist position + library progress as the reader scrolls.
            val firstVisible = listState.firstVisibleItemIndex
            LaunchedEffect(chapterIndex, firstVisible) {
                FreeBookFiles.savePosition(context.filesDir, book, chapterIndex, firstVisible)
                val total = chapters.sumOf { it.paragraphs.size }.coerceAtLeast(1)
                val before = chapters.take(chapterIndex).sumOf { it.paragraphs.size }
                viewModel.syncReaderProgress(book, (before + firstVisible).toFloat() / total)
            }

            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    OutlinedButton(onClick = { tocOpen = true }) {
                        Text(
                            stringResource(
                                R.string.reader_chapter_of,
                                chapterIndex + 1,
                                chapters.size,
                            ),
                            maxLines = 1,
                        )
                    }
                    DropdownMenu(expanded = tocOpen, onDismissRequest = { tocOpen = false }) {
                        chapters.forEachIndexed { index, item ->
                            DropdownMenuItem(
                                text = { Text("${index + 1}. ${item.title}", maxLines = 1) },
                                onClick = {
                                    chapterIndex = index
                                    tocOpen = false
                                },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { fontSize = (fontSize - 2f).coerceAtLeast(14f) }) {
                            Text("A-", maxLines = 1)
                        }
                        OutlinedButton(onClick = { fontSize = (fontSize + 2f).coerceAtMost(30f) }) {
                            Text("A+", maxLines = 1)
                        }
                    }
                }
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(chapter.paragraphs) { _, paragraph ->
                        Text(
                            text = paragraph,
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.7f).sp,
                            textAlign = TextAlign.Start,
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    OutlinedButton(
                        onClick = { if (chapterIndex > 0) chapterIndex-- },
                        enabled = chapterIndex > 0,
                    ) { Text(stringResource(R.string.reader_previous), maxLines = 1) }
                    Button(
                        onClick = { if (chapterIndex < chapters.lastIndex) chapterIndex++ },
                        enabled = chapterIndex < chapters.lastIndex,
                    ) { Text(stringResource(R.string.reader_next), maxLines = 1) }
                }
            }
        }
    }
}

@Composable
private fun PdfReader(viewModel: AppViewModel, book: FreeBook, file: File) {
    val context = LocalContext.current
    var renderer by remember(file) { mutableStateOf<PdfRenderer?>(null) }
    LaunchedEffect(file) {
        renderer = withContext(Dispatchers.IO) {
            runCatching {
                PdfRenderer(
                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY),
                )
            }.getOrNull()
        }
    }
    DisposableEffect(renderer) {
        onDispose { runCatching { renderer?.close() } }
    }
    val pdfRenderer = renderer
    if (pdfRenderer == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val saved = remember(book.url) { FreeBookFiles.loadPosition(context.filesDir, book) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = saved.first.coerceIn(0, (pdfRenderer.pageCount - 1).coerceAtLeast(0)),
    )
    val firstPage = listState.firstVisibleItemIndex
    LaunchedEffect(firstPage, pdfRenderer.pageCount) {
        FreeBookFiles.savePosition(context.filesDir, book, firstPage, 0)
        viewModel.syncReaderProgress(
            book,
            if (pdfRenderer.pageCount > 0) firstPage.toFloat() / pdfRenderer.pageCount else 0f,
        )
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(pdfRenderer.pageCount) { pageIndex ->
            var bitmap by remember(pdfRenderer, pageIndex) { mutableStateOf<Bitmap?>(null) }
            LaunchedEffect(pdfRenderer, pageIndex) {
                bitmap = withContext(Dispatchers.IO) {
                    runCatching {
                        synchronized(pdfRenderer) {
                            pdfRenderer.openPage(pageIndex).use { page ->
                                val width = 1080
                                val height = (width.toFloat() * page.height / page.width).toInt()
                                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
                                    it.eraseColor(android.graphics.Color.WHITE)
                                    page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                }
                            }
                        }
                    }.getOrNull()
                }
            }
            val pageBitmap = bitmap
            if (pageBitmap != null) {
                Image(
                    bitmap = pageBitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.reader_page, pageIndex + 1),
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
