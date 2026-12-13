package com.midroid5g.booksworld.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.midroid5g.booksworld.BooksWorldApp
import com.midroid5g.booksworld.LanguageContext
import com.midroid5g.booksworld.MainActivity
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.StreakCalculator
import com.midroid5g.booksworld.domain.WidgetBookPicker
import com.midroid5g.booksworld.ui.components.formatNumber
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/** Home-screen widget: current streak plus the book in progress. */
class ReadingWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as BooksWorldApp
        val localized = LanguageContext.wrap(context)
        val dao = app.database.readingDao()
        val books = dao.allBooksOnce()
        val sessions = dao.allSessionsOnce()
        val settings = app.settings.flow.first()
        val today = LocalDate.now()
        val pagesByDay = sessions
            .groupBy { LocalDate.ofEpochDay(it.readOn) }
            .mapValues { entry -> entry.value.sumOf { it.pagesRead } }
        val streak = StreakCalculator.compute(
            today = today,
            pagesByDay = pagesByDay,
            targetPages = settings.targetPages,
            restDaysPerMonth = settings.restDaysPerMonth,
            calendar = settings.calendar,
        ).current
        val book = WidgetBookPicker.pick(books, sessions)

        val streakText = localized.resources.getQuantityString(
            R.plurals.days_count,
            streak,
            streak,
        )
        val bookText = book?.title ?: localized.getString(R.string.widget_no_book)
        val pageText = book?.let {
            localized.getString(
                R.string.widget_page,
                formatNumber(it.currentPage),
                formatNumber(it.pageCount),
            )
        }

        provideContent {
            WidgetContent(
                appName = localized.getString(R.string.app_name),
                streakLabel = localized.getString(R.string.home_streak_label),
                streakText = streakText,
                bookText = bookText,
                pageText = pageText,
            )
        }
    }
}

@Composable
private fun WidgetContent(
    appName: String,
    streakLabel: String,
    streakText: String,
    bookText: String,
    pageText: String?,
) {
    val ink = ColorProvider(androidx.compose.ui.graphics.Color(0xFF2A241B))
    val muted = ColorProvider(androidx.compose.ui.graphics.Color(0xFF5B5142))
    val amber = ColorProvider(androidx.compose.ui.graphics.Color(0xFFA9701C))
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(androidx.compose.ui.graphics.Color(0xFFFCF7EE)))
            .clickable(actionStartActivity(Intent().setClassName(
                "com.midroid5g.booksworld",
                MainActivity::class.java.name,
            )))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = appName,
            style = TextStyle(color = amber, fontSize = 13.sp, fontWeight = FontWeight.Bold),
        )
        Text(
            text = streakText,
            style = TextStyle(color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold),
        )
        Text(
            text = streakLabel,
            style = TextStyle(color = muted, fontSize = 12.sp),
        )
        Text(
            text = bookText,
            style = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Medium),
            maxLines = 2,
        )
        if (pageText != null) {
            Text(
                text = pageText,
                style = TextStyle(color = muted, fontSize = 12.sp),
            )
        }
    }
}

class ReadingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ReadingWidget()
}

object ReadingWidgetUpdater {
    suspend fun update(context: Context) {
        runCatching { ReadingWidget().updateAll(context) }
    }
}
