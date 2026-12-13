package com.midroid5g.booksworld.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withTranslation
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.YearRecap
import com.midroid5g.booksworld.ui.components.formatNumber
import java.util.Locale

/** Shareable PNG summary of a reading year, in the reading card's style. */
object YearCard {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350
    private const val PAPER = "#FCF7EE"
    private const val INK = "#2A241B"
    private const val INK_MUTED = "#5B5142"
    private const val AMBER = "#A9701C"

    fun render(context: Context, recap: YearRecap): Bitmap {
        val bitmap = createBitmap(WIDTH, HEIGHT)
        val canvas = Canvas(bitmap)
        canvas.drawColor(PAPER.toColorInt())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = AMBER.toColorInt()
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), 18f, paint)
        canvas.drawRect(0f, HEIGHT - 18f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)

        val regular = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic_regular)
        val semiBold = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic_semibold)
        val locale = Locale.getDefault()

        fun textPaint(size: Float, bold: Boolean, color: String) =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = (if (bold) semiBold else regular) ?: Typeface.SANS_SERIF
                textSize = size
                this.color = color.toColorInt()
                textLocale = locale
            }

        fun drawLine(text: String, y: Float, size: Float, bold: Boolean, color: String): Float {
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, textPaint(size, bold, color), WIDTH - 192)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.ANYRTL_LTR)
                .setMaxLines(2)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
            canvas.withTranslation(96f, y) { layout.draw(this) }
            return y + layout.height
        }

        var y = 150f
        y = drawLine(
            context.getString(R.string.year_recap_card_title, formatNumber(recap.year)),
            y, 64f, true, INK,
        ) + 70f
        val rows = listOf(
            context.getString(R.string.year_recap_finished) to recap.finishedBooks,
            context.getString(R.string.year_recap_pages) to recap.totalPages,
            context.getString(R.string.year_recap_days) to recap.readingDays,
            context.getString(R.string.year_recap_streak) to recap.longestStreak,
        )
        rows.forEach { (label, value) ->
            y = drawLine(formatNumber(value), y, 72f, true, AMBER) + 6f
            y = drawLine(label, y, 38f, false, INK_MUTED) + 46f
        }
        recap.topAuthors.firstOrNull()?.let { top ->
            y = drawLine(
                "${context.getString(R.string.year_recap_authors)}: ${top.author}",
                y + 10f, 40f, false, INK,
            )
        }

        val footer = textPaint(40f, true, AMBER).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText(
            context.getString(R.string.card_app_name),
            WIDTH / 2f,
            HEIGHT - 70f,
            footer,
        )
        return bitmap
    }
}
