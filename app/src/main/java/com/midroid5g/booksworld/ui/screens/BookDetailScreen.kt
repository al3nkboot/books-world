package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.data.ReadingSession
import com.midroid5g.booksworld.domain.BookStatus
import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.ReadingTimer
import com.midroid5g.booksworld.domain.PaceCalculator
import com.midroid5g.booksworld.domain.remainingPages
import com.midroid5g.booksworld.domain.progressPercent
import com.midroid5g.booksworld.domain.status
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.CoverImage
import com.midroid5g.booksworld.ui.components.SessionDateField
import com.midroid5g.booksworld.ui.components.formatDay
import com.midroid5g.booksworld.ui.components.localizeDigits
import com.midroid5g.booksworld.ui.components.normalizeDigits
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn

@Composable
fun BookDetailScreen(
    viewModel: AppViewModel,
    bookId: Long,
    onEdit: () -> Unit,
    onBack: () -> Unit,
) {
    val book by remember(bookId) { viewModel.bookFlow(bookId) }.collectAsState(initial = null)
    val sessions by viewModel.sessions.collectAsState()
    val bookSessions = sessions.filter { it.bookId == bookId }
    val settings by viewModel.settings.collectAsState()
    var confirmDelete by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<ReadingSession?>(null) }
    val tags by viewModel.tags.collectAsState()
    val bookTags by viewModel.bookTags.collectAsState()
    val timer by viewModel.timer.collectAsState()
    var newTag by remember { mutableStateOf("") }
    var timerDialogSeconds by remember { mutableStateOf<Long?>(null) }

    val current = book
    if (current == null) {
        Text(
            text = stringResource(R.string.book_not_found),
            modifier = Modifier.padding(24.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        return
    }

    // A short book leaves the screen mostly empty, so the content is centred in the viewport
    // until the sessions list is long enough to fill it.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CoverImage(
                    path = current.coverInternalPath,
                    contentDescription = stringResource(R.string.field_cover),
                    modifier = Modifier
                        .size(width = 104.dp, height = 148.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = current.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = current.author?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.book_no_author),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(current.status().labelRes()),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = pluralStringResource(
                            R.plurals.book_pages_progress,
                            current.pageCount,
                            current.currentPage,
                            current.pageCount,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { current.progressPercent() / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            val estimate = PaceCalculator.estimate(
                sessions = bookSessions,
                remainingPages = current.remainingPages(),
                todayEpochDay = java.time.LocalDate.now().toEpochDay(),
            )
            if (estimate != null) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(
                            R.string.book_finish_estimate,
                            formatDay(estimate.finishEpochDay, settings.calendar),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = pluralStringResource(
                            R.plurals.book_finish_in_days,
                            estimate.daysRemaining,
                            estimate.daysRemaining,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }


            HorizontalDivider()

            Text(
                text = stringResource(R.string.book_shelf_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = current.shelf == null,
                    onClick = { viewModel.setShelf(bookId, null) },
                    label = { Text(stringResource(R.string.book_shelf_none)) },
                )
                listOf(BookStatus.WANT_TO_READ, BookStatus.ABANDONED).forEach { shelf ->
                    FilterChip(
                        selected = current.shelf == shelf.name,
                        onClick = {
                            viewModel.setShelf(
                                bookId,
                                if (current.shelf == shelf.name) null else shelf,
                            )
                        },
                        label = { Text(stringResource(shelf.labelRes())) },
                    )
                }
            }

            Text(
                text = stringResource(R.string.book_tags_title),
                style = MaterialTheme.typography.titleMedium,
            )
            val myTags = bookTags.filter { it.bookId == bookId }
                .mapNotNull { link -> tags.firstOrNull { it.id == link.tagId } }
            if (myTags.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    myTags.forEach { tag ->
                        InputChip(
                            selected = false,
                            onClick = { viewModel.removeTag(bookId, tag.id) },
                            label = { Text(tag.name + " \u00d7") },
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it.take(40) },
                    label = { Text(stringResource(R.string.book_tag_hint)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        viewModel.addTag(bookId, newTag)
                        newTag = ""
                    },
                    enabled = newTag.isNotBlank(),
                ) { Text(stringResource(R.string.book_tag_add)) }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.timer_title),
                style = MaterialTheme.typography.titleMedium,
            )
            val running = timer?.takeIf { it.bookId == bookId }
            if (running == null) {
                Button(
                    onClick = { viewModel.startTimer(bookId) },
                    enabled = current.remainingPages() > 0,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.timer_start)) }
            } else {
                var elapsed by remember(running.startedAtMillis) {
                    mutableStateOf(
                        (System.currentTimeMillis() - running.startedAtMillis) / 1000,
                    )
                }
                LaunchedEffect(running.startedAtMillis) {
                    while (true) {
                        elapsed =
                            (System.currentTimeMillis() - running.startedAtMillis) / 1000
                        kotlinx.coroutines.delay(1000)
                    }
                }
                Text(
                    text = localizeDigits(ReadingTimer.formatDuration(elapsed)),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { timerDialogSeconds = viewModel.stopTimer() },
                        modifier = Modifier.weight(1f),
                    ) { Text(stringResource(R.string.timer_finish)) }
                    OutlinedButton(
                        onClick = { viewModel.cancelTimer() },
                        modifier = Modifier.weight(1f),
                    ) { Text(stringResource(R.string.timer_cancel)) }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.action_edit),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.action_delete),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.book_sessions_title),
                style = MaterialTheme.typography.titleMedium,
            )
            if (bookSessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.book_sessions_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                bookSessions.forEach { session ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editingSession = session },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = formatDay(session.readOn, settings.calendar),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.book_session_pages,
                                        session.pagesRead,
                                        session.pagesRead,
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = stringResource(
                                        R.string.session_edit_title,
                                    ),
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }


    timerDialogSeconds?.let { seconds ->
        val todayPages = sessions
            .filter { it.readOn == java.time.LocalDate.now().toEpochDay() }
            .sumOf { it.pagesRead }
        val suggested = ReadingTimer.suggestedPages(
            goalRemaining = settings.targetPages - todayPages,
            lastLoggedPages = bookSessions.firstOrNull()?.pagesRead,
            bookRemaining = current.remainingPages(),
        )
        var text by remember(seconds) { mutableStateOf(suggested.toString()) }
        val pages = normalizeDigits(text).toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { timerDialogSeconds = null },
            title = { Text(stringResource(R.string.timer_log_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(
                            R.string.timer_duration,
                            localizeDigits(ReadingTimer.formatDuration(seconds)),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedTextField(
                        value = text,
                        onValueChange = { value ->
                            text = normalizeDigits(value).filter { it.isDigit() }.take(5)
                        },
                        label = { Text(stringResource(R.string.home_add_pages)) },
                        singleLine = true,
                        isError = pages > current.remainingPages(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        timerDialogSeconds = null
                        viewModel.logPages(bookId, pages)
                    },
                    enabled = pages in 1..current.remainingPages(),
                ) { Text(stringResource(R.string.action_add)) }
            },
            dismissButton = {
                TextButton(onClick = { timerDialogSeconds = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    editingSession?.let { session ->
        val othersTotal = bookSessions
            .filter { it.id != session.id }
            .sumOf { it.pagesRead }
        EditSessionDialog(
            session = session,
            maxPages = (current.pageCount - othersTotal).coerceAtLeast(0),
            calendar = settings.calendar,
            onDismiss = { editingSession = null },
            onSave = { pages, readOnEpochDay ->
                editingSession = null
                viewModel.updateSession(session, pages, readOnEpochDay)
            },
            onDelete = {
                editingSession = null
                viewModel.deleteSession(session)
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.book_delete_title)) },
            text = { Text(stringResource(R.string.book_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteBook(bookId)
                    onBack()
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun EditSessionDialog(
    session: ReadingSession,
    maxPages: Int,
    calendar: CalendarType,
    onDismiss: () -> Unit,
    onSave: (Int, Long) -> Unit,
    onDelete: () -> Unit,
) {
    var text by remember(session.id) { mutableStateOf(session.pagesRead.toString()) }
    var readOnEpochDay by remember(session.id) { mutableLongStateOf(session.readOn) }
    var confirmDelete by remember { mutableStateOf(false) }
    val pages = normalizeDigits(text).toIntOrNull() ?: 0
    val exceedsBook = pages > maxPages

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.session_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { value ->
                        text = normalizeDigits(value).filter { it.isDigit() }.take(5)
                    },
                    label = { Text(stringResource(R.string.home_add_pages)) },
                    singleLine = true,
                    isError = exceedsBook,
                    supportingText = if (exceedsBook) {
                        {
                            Text(
                                text = stringResource(R.string.error_session_exceeds_book),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                SessionDateField(
                    epochDay = readOnEpochDay,
                    calendar = calendar,
                    onDateChange = { readOnEpochDay = it },
                )
                TextButton(onClick = { confirmDelete = true }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = stringResource(R.string.session_delete),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(pages, readOnEpochDay) },
                enabled = pages in 1..maxPages,
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.session_delete_title)) },
            text = { Text(stringResource(R.string.session_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
