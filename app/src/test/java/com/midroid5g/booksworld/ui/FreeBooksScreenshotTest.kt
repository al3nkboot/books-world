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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.data.FreeBookCatalog
import com.midroid5g.booksworld.data.FreeBookLanguage
import com.midroid5g.booksworld.domain.ThemeMode
import com.midroid5g.booksworld.ui.screens.FreeBookCard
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
 * Screenshot test for free-books cards (Arabic RTL and English, 200% font),
 * same pattern as BookDetailScreenshotTest. Renders real PNGs under
 * build/screenshots/free-books and fails on a blank render.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "ar-w360dp-h800dp-xhdpi")
class FreeBooksScreenshotTest {

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun arabicCardsRtl() = shoot("free_books_ar_rtl") {
        Column(Modifier.padding(16.dp)) {
            FreeBookCatalog.books
                .filter { it.language == FreeBookLanguage.ARABIC }
                .take(3)
                .forEach { FreeBookCard(it, alreadyInLibrary = false, onAdd = {}) }
        }
    }

    @Test
    fun englishCardsFont200() = shoot("free_books_en_font200", fontScale = 2f) {
        Column(Modifier.padding(16.dp)) {
            FreeBookCatalog.books
                .filter { it.language == FreeBookLanguage.ENGLISH }
                .take(2)
                .forEach { FreeBookCard(it, alreadyInLibrary = true, onAdd = {}) }
        }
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
        val dir = File("build/screenshots/free-books").apply { mkdirs() }
        val file = File(dir, "$name.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("$name rendered blank", file.length() > 4_000)
    }
}
