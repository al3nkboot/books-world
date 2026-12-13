package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.data.ReadingSession
import com.midroid5g.booksworld.domain.BookStatus
import com.midroid5g.booksworld.domain.CalendarMonth
import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.Calendars
import com.midroid5g.booksworld.domain.DayState
import com.midroid5g.booksworld.domain.StreakCalculator
import com.midroid5g.booksworld.domain.status
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.formatDay
import com.midroid5g.booksworld.ui.components.formatNumber
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import androidx.compose.runtime.mutableIntStateOf

@Composable
fun AchievementsScreen(viewModel: AppViewModel, onOpenYearRecap: () -> Unit = {}) {
    val settings by viewModel.settings.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val books by viewModel.books.collectAsState()

    val today = LocalDate.now()
    val locale = Locale.getDefault()
    val pagesByDay = remember(sessions) {
        sessions.groupBy { LocalDate.ofEpochDay(it.readOn) }.mapValues { entry ->
            entry.value.sumOf { it.pagesRead }
        }
    }
    val stats = remember(pagesByDay, settings) {
        StreakCalculator.compute(
            today = today,
            pagesByDay = pagesByDay,
            targetPages = settings.targetPages,
            restDaysPerMonth = settings.restDaysPerMonth,
            calendar = settings.calendar,
        )
    }

    var type by remember(settings.calendar) { mutableStateOf(settings.calendar) }
    var year by remember(type) { mutableIntStateOf(Calendars.of(today, type).year) }
    var month by remember(type) { mutableIntStateOf(Calendars.of(today, type).month) }
    val shown = CalendarMonth(year, month)

    val finished = books.filter { it.status() == BookStatus.FINISHED }
    val reading = books.filter { it.status() == BookStatus.READING }
    val titles = books.associate { it.id to it.title }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp,
            top = 16.dp,
            end = 16.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = {
                            val next = Calendars.plusMonths(shown, -1, type)
                            year = next.year
                            month = next.month
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.calendar_month_prev),
                            )
                        }
                        Text(
                            text = Calendars.title(shown, type, locale),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        IconButton(onClick = {
                            val next = Calendars.plusMonths(shown, 1, type)
                            year = next.year
                            month = next.month
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.calendar_month_next),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = type == CalendarType.GREGORIAN,
                            onClick = { type = CalendarType.GREGORIAN },
                            label = { Text(stringResource(R.string.calendar_gregorian)) },
                        )
                        FilterChip(
                            selected = type == CalendarType.HIJRI,
                            onClick = { type = CalendarType.HIJRI },
                            label = { Text(stringResource(R.string.calendar_hijri)) },
                        )
                    }

                    WeekdayHeader(locale = locale)
                    MonthGrid(
                        month = shown,
                        type = type,
                        today = today,
                        pagesByDay = pagesByDay,
                        targetPages = settings.targetPages,
                        restDays = stats.restDays,
                    )
                }
            }
        }

        item {
            Button(onClick = onOpenYearRecap, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.year_recap_open))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LegendDot(DayState.GOAL_MET, stringResource(R.string.legend_goal))
                LegendDot(DayState.PARTIAL, stringResource(R.string.legend_partial))
                LegendDot(DayState.REST, stringResource(R.string.legend_rest))
            }
        }

        item {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (books.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (finished.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.history_finished)) }
            items(finished, key = { "f-${it.id}" }) { HistoryBookRow(it) }
        }
        if (reading.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.history_reading)) }
            items(reading, key = { "r-${it.id}" }) { HistoryBookRow(it) }
        }
        if (sessions.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.history_sessions)) }
            items(sessions, key = { "s-${it.id}" }) { session ->
                SessionRow(session, titles[session.bookId].orEmpty(), type)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun WeekdayHeader(locale: Locale) {
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    Row(modifier = Modifier.fillMaxWidth()) {
        for (index in 0 until 7) {
            val day = firstDay.plus((index % 7).toLong())
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = day.getDisplayName(TextStyle.SHORT, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MonthGrid(
    month: CalendarMonth,
    type: CalendarType,
    today: LocalDate,
    pagesByDay: Map<LocalDate, Int>,
    targetPages: Int,
    restDays: Set<LocalDate>,
) {
    val locale = Locale.getDefault()
    val dates = Calendars.dates(month, type)
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek.value
    val offset = ((dates.first().dayOfWeek.value - firstDayOfWeek) + 7) % 7
    val cells: List<LocalDate?> = List(offset) { null } + dates

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { date ->
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f)) {
                        if (date != null) {
                            DayCell(
                                date = date,
                                type = type,
                                today = today,
                                state = StreakCalculator.stateOf(
                                    date = date,
                                    today = today,
                                    pagesByDay = pagesByDay,
                                    targetPages = targetPages,
                                    restDays = restDays,
                                ),
                            )
                        }
                    }
                }
                repeat(7 - week.size) {
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, type: CalendarType, today: LocalDate, state: DayState) {
    val scheme = MaterialTheme.colorScheme
    val background = when (state) {
        DayState.GOAL_MET -> scheme.primary
        DayState.PARTIAL -> scheme.primaryContainer
        DayState.REST -> scheme.surfaceVariant
        else -> Color.Transparent
    }
    val textColor = when (state) {
        DayState.GOAL_MET -> scheme.onPrimary
        DayState.PARTIAL -> scheme.onPrimaryContainer
        DayState.REST -> scheme.onSurfaceVariant
        DayState.FUTURE -> scheme.onSurfaceVariant.copy(alpha = 0.5f)
        else -> scheme.onSurface
    }
    val isToday = date == today
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .then(
                if (isToday) {
                    Modifier.border(1.5.dp, scheme.primary, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = formatNumber(Calendars.dayOfMonth(date, type)),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
        )
    }
}

@Composable
private fun LegendDot(state: DayState, label: String) {
    val scheme = MaterialTheme.colorScheme
    val color = when (state) {
        DayState.GOAL_MET -> scheme.primary
        DayState.PARTIAL -> scheme.primaryContainer
        else -> scheme.surfaceVariant
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun HistoryBookRow(book: Book) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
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
        }
    }
}

@Composable
private fun SessionRow(session: ReadingSession, bookTitle: String, calendar: CalendarType) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bookTitle,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatDay(session.readOn, calendar),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = pluralStringResource(
                R.plurals.book_session_pages,
                session.pagesRead,
                session.pagesRead,
            ),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
