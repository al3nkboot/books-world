package com.midroid5g.booksworld.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.data.Book
import com.midroid5g.booksworld.domain.ThemeMode
import com.midroid5g.booksworld.ui.screens.BookDetailHeader
import com.midroid5g.booksworld.ui.screens.BookDetailLoading
import com.midroid5g.booksworld.ui.screens.BookDetailNotFound
import com.midroid5g.booksworld.ui.screens.BookSessionsEmpty
import com.midroid5g.booksworld.ui.theme.BooksWorldTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Screenshot test for the redesigned book detail header and its designed
 * states, Arabic RTL at normal and 200% font. Renders real PNGs under
 * build/screenshots/book-detail for preview and fails on a blank render.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "ar-w360dp-h800dp-xhdpi")
class BookDetailScreenshotTest {

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val sampleBook = Book(
        id = 1,
        title = "مقدمة ابن خلدون",
        author = "عبد الرحمن بن خلدون",
        pageCount = 640,
        currentPage = 213,
    )

    @Test
    fun headerArabicRtl() = shoot("header_ar_rtl") {
        Column(Modifier.padding(24.dp)) {
            BookDetailHeader(book = sampleBook, coverTint = Color(0xFF0E7C86))
        }
    }

    @Test
    fun headerArabicRtlFont200() = shoot("header_ar_rtl_font200", fontScale = 2f) {
        Column(Modifier.padding(24.dp)) {
            BookDetailHeader(book = sampleBook, coverTint = Color(0xFF8E3B63))
        }
    }

    @Test
    fun headerNoCoverFallsBackToPrimary() = shoot("header_no_cover") {
        Column(Modifier.padding(24.dp)) {
            BookDetailHeader(book = sampleBook.copy(author = null, currentPage = 0), coverTint = null)
        }
    }

    @Test
    fun loadingState() = shoot("loading_ar") { BookDetailLoading() }

    @Test
    fun notFoundState() = shoot("not_found_ar") { BookDetailNotFound(onBack = {}) }

    @Test
    fun emptySessionsState() = shoot("sessions_empty_ar") {
        Column(Modifier.padding(24.dp)) { BookSessionsEmpty() }
    }

    private fun shoot(name: String, fontScale: Float = 1f, content: @Composable () -> Unit) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(density.density, fontScale),
            ) {
                BooksWorldTheme(ThemeMode.LIGHT) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                    ) { content() }
                }
            }
        }
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val dir = File("build/screenshots/book-detail").apply { mkdirs() }
        val file = File(dir, "$name.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("$name rendered blank", file.length() > 4_000)
        val colours = HashSet<Int>()
        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                colours.add(bitmap.getPixel(x, y))
                x += 4
            }
            y += 4
        }
        assertTrue("$name has too few colours: ${colours.size}", colours.size > 12)
    }
}
