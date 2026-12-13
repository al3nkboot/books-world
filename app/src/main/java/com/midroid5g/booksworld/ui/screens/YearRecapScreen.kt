package com.midroid5g.booksworld.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.YearRecapCalculator
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.formatDay
import com.midroid5g.booksworld.ui.components.formatNumber
import com.midroid5g.booksworld.ui.share.ReadingCard
import com.midroid5g.booksworld.ui.share.YearCard
import java.time.LocalDate

@Composable
fun YearRecapScreen(viewModel: AppViewModel) {
    val books by viewModel.books.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    val currentYear = LocalDate.now().year
    var year by remember { mutableIntStateOf(currentYear) }
    val recap = remember(year, books, sessions) {
        YearRecapCalculator.compute(year, books, sessions)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { year -= 1 }) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.year_recap_prev),
                )
            }
            Text(
                text = formatNumber(year),
                style = MaterialTheme.typography.titleLarge,
            )
            IconButton(onClick = { year += 1 }, enabled = year < currentYear) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.year_recap_next),
                )
            }
        }

        if (recap.totalPages == 0 && recap.finishedBooks == 0) {
            Text(
                text = stringResource(R.string.year_recap_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                value = formatNumber(recap.finishedBooks),
                label = stringResource(R.string.year_recap_finished),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                value = formatNumber(recap.totalPages),
                label = stringResource(R.string.year_recap_pages),
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                value = formatNumber(recap.readingDays),
                label = stringResource(R.string.year_recap_days),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                value = pluralStringResource(
                    R.plurals.days_count,
                    recap.longestStreak,
                    recap.longestStreak,
                ),
                label = stringResource(R.string.year_recap_streak),
                modifier = Modifier.weight(1f),
            )
        }

        recap.bestDayEpochDay?.let { bestDay ->
            Text(
                text = stringResource(
                    R.string.year_recap_best_day,
                    formatDay(bestDay, settings.calendar),
                    pluralStringResource(
                        R.plurals.book_session_pages,
                        recap.bestDayPages,
                        recap.bestDayPages,
                    ),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.year_recap_months),
                    style = MaterialTheme.typography.titleMedium,
                )
                MonthBars(recap.pagesByMonth)
            }
        }

        if (recap.topAuthors.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.year_recap_authors),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    recap.topAuthors.forEach { author ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(author.author, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = pluralStringResource(
                                    R.plurals.book_session_pages,
                                    author.pages,
                                    author.pages,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { ReadingCard.share(context, YearCard.render(context, recap)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.year_recap_share))
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MonthBars(pagesByMonth: List<Int>) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val max = pagesByMonth.maxOrNull()?.coerceAtLeast(1) ?: 1
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
    ) {
        val slot = size.width / 12f
        val barWidth = slot * 0.55f
        pagesByMonth.forEachIndexed { index, pages ->
            val x = index * slot + (slot - barWidth) / 2f
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(x, 0f),
                size = Size(barWidth, size.height),
                cornerRadius = CornerRadius(6f, 6f),
            )
            val height = size.height * pages / max
            if (height > 0f) {
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, size.height - height),
                    size = Size(barWidth, height),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth()) {
        (1..12).forEach { month ->
            Text(
                text = formatNumber(month),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
