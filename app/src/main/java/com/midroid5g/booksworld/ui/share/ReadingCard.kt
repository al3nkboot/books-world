package com.midroid5g.booksworld.ui.share

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.midroid5g.booksworld.BuildConfig
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.data.Book
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/** Draws the shareable reading card and writes it to the gallery or a share intent. */
object ReadingCard {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350
    private const val PAPER = "#FCF7EE"
    private const val INK = "#2A241B"
    private const val INK_MUTED = "#5B5142"
    private const val AMBER = "#A9701C"

    fun render(context: Context, book: Book): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor(PAPER))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.parseColor(AMBER)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), 18f, paint)
        canvas.drawRect(0f, HEIGHT - 18f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)

        val regular = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic_regular)
        val semiBold = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic_semibold)
        val locale = Locale.getDefault()

        val coverSize = 300f
        val coverTop = 170f
        val cover = book.coverInternalPath?.let { path ->
            File(context.filesDir, path).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) }
        }

        var textLeft = 96f
        var textWidth = (WIDTH - 192).toFloat()
        if (cover != null) {
            drawCover(canvas, cover, 96f, coverTop, coverSize, coverSize * 1.4f)
            textLeft = 444f
            textWidth = WIDTH - 96f - textLeft
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = semiBold ?: Typeface.SERIF
            textSize = 56f
            color = Color.parseColor(INK)
            textLocale = locale
        }
        val titleLayout = StaticLayout.Builder
            .obtain(book.title, 0, book.title.length, titlePaint, textWidth.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.ANYRTL_LTR)
            .setLineSpacing(0f, 1.08f)
            .setMaxLines(4)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        canvas.translate(textLeft, coverTop + 20f)
        titleLayout.draw(canvas)
        canvas.restore()

        var y = coverTop + 20f + titleLayout.height + 28f
        book.author?.takeIf { it.isNotBlank() }?.let { author ->
            val authorPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = regular ?: Typeface.SANS_SERIF
                textSize = 38f
                color = Color.parseColor(INK_MUTED)
                textLocale = locale
            }
            val authorLayout = StaticLayout.Builder
                .obtain(author, 0, author.length, authorPaint, textWidth.toInt())
                .setMaxLines(2)
                .setEllipsize(TextUtils.TruncateAt.END)
                .setTextDirection(TextDirectionHeuristics.ANYRTL_LTR)
                .build()
            canvas.save()
            canvas.translate(textLeft, y)
            authorLayout.draw(canvas)
            canvas.restore()
            y += authorLayout.height + 24f
        }

        book.overallRating?.let { rating ->
            val starSize = 34f
            val gap = 16f
            var x = textLeft
            val cy = y + starSize
            for (index in 1..5) {
                drawStar(canvas, x + starSize, cy, starSize, index <= rating)
                x += starSize * 2 + gap
            }
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = semiBold ?: Typeface.SERIF
            textSize = 40f
            textAlign = Paint.Align.CENTER
            color = Color.parseColor(AMBER)
            textLocale = locale
        }
        canvas.drawText(
            context.getString(R.string.card_app_name),
            WIDTH / 2f,
            HEIGHT - 70f,
            footerPaint,
        )
        return bitmap
    }

    private fun drawCover(canvas: Canvas, cover: Bitmap, left: Float, top: Float, width: Float, height: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val shader = BitmapShader(cover, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val scale = maxOf(width / cover.width, height / cover.height)
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(
                left - (cover.width * scale - width) / 2f,
                top - (cover.height * scale - height) / 2f,
            )
        }
        shader.setLocalMatrix(matrix)
        paint.shader = shader
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), 18f, 18f, paint)
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, filled: Boolean) {
        val path = Path()
        val points = 5
        val inner = radius * 0.42f
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) radius else inner
            val angle = (-Math.PI / 2) + i * Math.PI / points
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = if (filled) Paint.Style.FILL else Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.parseColor(AMBER)
        canvas.drawPath(path, paint)
    }

    fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
        val name = "booksworld_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/BooksWorld",
                    )
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: return false
                true
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.insertImage(resolver, bitmap, name, null) != null
            }
        }.getOrDefault(false)
    }

    fun share(context: Context, bitmap: Bitmap): Boolean = runCatching {
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "reading_card.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        val uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, context.getString(R.string.share_card_chooser)),
        )
        true
    }.getOrDefault(false)
}
