package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.BookStatus
import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.Calendars
import com.midroid5g.booksworld.domain.DayState
import com.midroid5g.booksworld.domain.StreakCalculator
import com.midroid5g.booksworld.domain.status
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.EmptyState
import com.midroid5g.booksworld.ui.components.ProgressRing
import com.midroid5g.booksworld.ui.components.SessionDateField
import com.midroid5g.booksworld.ui.components.normalizeDigits
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import com.midroid5g.booksworld.ui.components.formatNumber
import androidx.compose.runtime.mutableLongStateOf

@Composable
fun HomeScreen(viewModel: AppViewModel, onOpenLibrary: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val books by viewModel.books.collectAsState()

    val today = LocalDate.now()
    val pagesByDay = remember(sessions) {
        sessions.groupBy { LocalDate.ofEpochDay(it.readOn) }.mapValues { entry ->
            entry.value.sumOf { it.pagesRead }
        }
    }
    val todayPages = pagesByDay[today] ?: 0
    val stats = remember(pagesByDay, settings) {
        StreakCalculator.compute(
            today = today,
            pagesByDay = pagesByDay,
            targetPages = settings.targetPages,
            restDaysPerMonth = settings.restDaysPerMonth,
            calendar = settings.calendar,
        )
    }
    val progress = if (settings.targetPages > 0) {
        (todayPages.toFloat() / settings.targetPages).coerceIn(0f, 1f)
    } else {
        0f
    }

    val activeBooks = books.filter {
        it.status() == BookStatus.NEW || it.status() == BookStatus.READING
    }
    var selectedId by rememberSaveable { mutableLongStateOf(0L) }
    val selectedBook = when {
        activeBooks.size == 1 -> activeBooks.first()
        else -> activeBooks.firstOrNull { it.id == selectedId }
    }
    var showCustom by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProgressRing(progress = progress, modifier = Modifier.size(220.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = pluralStringResource(
                        R.plurals.home_progress_label,
                        settings.targetPages,
                        todayPages,
                        settings.targetPages,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.home_today),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (todayPages >= settings.targetPages) {
                        stringResource(R.string.home_goal_done)
                    } else {
                        pluralStringResource(
                            R.plurals.home_remaining,
                            (settings.targetPages - todayPages).coerceAtLeast(0),
                            (settings.targetPages - todayPages).coerceAtLeast(0),
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, start = 12.dp, end = 12.dp),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.days_count,
                            stats.current,
                            stats.current,
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.home_streak_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = formatNumber(
                            (settings.restDaysPerMonth - stats.restUsedThisMonth).coerceAtLeast(0),
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.settings_rest_days),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_log_pages),
                    style = MaterialTheme.typography.titleMedium,
                )

                if (activeBooks.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.library_empty_title),
                        body = stringResource(R.string.home_no_active_book),
                    )
                    OutlinedButton(onClick = onOpenLibrary, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.nav_library))
                    }
                } else {
                    if (activeBooks.size > 1) {
                        Text(
                            text = stringResource(R.string.home_choose_book),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            activeBooks.forEach { book ->
                                FilterChip(
                                    selected = selectedBook?.id == book.id,
                                    onClick = { selectedId = book.id },
                                    label = { Text(book.title, maxLines = 1) },
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 5, 10).forEach { amount ->
                            OutlinedButton(
                                onClick = { selectedBook?.let { viewModel.logPages(it.id, amount) } },
                                enabled = selectedBook != null,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(stringResource(R.string.home_add_amount, amount))
                            }
                        }
                    }
                    Button(
                        onClick = { showCustom = true },
                        enabled = selectedBook != null,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.home_custom_pages))
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_month_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                MonthStars(
                    today = today,
                    pagesByDay = pagesByDay,
                    targetPages = settings.targetPages,
                    restDays = stats.restDays,
                    calendarType = settings.calendar,
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.home_rest_remaining,
                        stats.restRemaining,
                        stats.restRemaining,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showCustom) {
        val book = selectedBook
        val loggedTotal = sessions
            .filter { it.bookId == book?.id }
            .sumOf { it.pagesRead }
        CustomPagesDialog(
            remainingPages = ((book?.pageCount ?: 0) - loggedTotal).coerceAtLeast(0),
            calendar = settings.calendar,
            onDismiss = { showCustom = false },
            onConfirm = { pages, readOnEpochDay ->
                showCustom = false
                book?.let { viewModel.logPages(it.id, pages, readOnEpochDay) }
            },
        )
    }
}

@Composable
private fun MonthStars(
    today: LocalDate,
    pagesByDay: Map<LocalDate, Int>,
    targetPages: Int,
    restDays: Set<LocalDate>,
    calendarType: CalendarType,
) {
    val month = Calendars.of(today, calendarType)
    val dates = Calendars.dates(month, calendarType)
    val firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek.value
    val offset = ((dates.first().dayOfWeek.value - firstDayOfWeek) + 7) % 7
    val cells: List<LocalDate?> = List(offset) { null } + dates

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (date != null) {
                            val state = StreakCalculator.stateOf(
                                date = date,
                                today = today,
                                pagesByDay = pagesByDay,
                                targetPages = targetPages,
                                restDays = restDays,
                            )
                            when (state) {
                                DayState.GOAL_MET -> Icon(
                                    Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                DayState.REST -> Icon(
                                    painterResource(R.drawable.ic_star_outline),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                DayState.PARTIAL -> Icon(
                                    Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    modifier = Modifier.size(22.dp),
                                )
                                else -> Icon(
                                    painterResource(R.drawable.ic_star_outline),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
                repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun CustomPagesDialog(
    remainingPages: Int,
    calendar: CalendarType,
    onDismiss: () -> Unit,
    onConfirm: (Int, Long) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    var readOnEpochDay by remember {
        mutableLongStateOf(LocalDate.now().toEpochDay())
    }
    val pages = normalizeDigits(text).toIntOrNull() ?: 0
    val exceedsBook = pages > remainingPages
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_custom_pages)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { value ->
                        text = normalizeDigits(value).filter { it.isDigit() }.take(4)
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(pages, readOnEpochDay) },
                enabled = pages in 1..remainingPages,
            ) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
