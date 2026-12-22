package com.midroid5g.booksworld.ui.components

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.midroid5g.booksworld.data.CoverDecoding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min

/**
 * Average colour of packed ARGB pixels, ignoring transparent and near-grey
 * pixels so a pale cover does not wash the header out. Returns null when
 * nothing usable remains, and the caller falls back to the app colour.
 */
internal fun averageCoverColor(pixels: IntArray): Color? {
    var r = 0L
    var g = 0L
    var b = 0L
    var count = 0
    for (pixel in pixels) {
        val alpha = (pixel ushr 24) and 0xFF
        if (alpha < 128) continue
        val red = (pixel shr 16) and 0xFF
        val green = (pixel shr 8) and 0xFF
        val blue = pixel and 0xFF
        val spread = max(red, max(green, blue)) - min(red, min(green, blue))
        if (spread < 24) continue
        r += red
        g += green
        b += blue
        count++
    }
    if (count == 0) return null
    return Color(
        red = (r / count).toInt(),
        green = (g / count).toInt(),
        blue = (b / count).toInt(),
    )
}

/** Blends [tint] into [surface] so header text keeps readable contrast. */
internal fun headerTint(tint: Color, surface: Color, dark: Boolean): Color {
    val fraction = if (dark) 0.42f else 0.30f
    return Color(
        red = surface.red + (tint.red - surface.red) * fraction,
        green = surface.green + (tint.green - surface.green) * fraction,
        blue = surface.blue + (tint.blue - surface.blue) * fraction,
    )
}

/** Black or white, whichever reads better on [background]. */
internal fun onTintColor(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF1D1A14) else Color.White

/**
 * Dominant cover colour for the detail header, decoded tiny on IO.
 * Null while loading, without a cover, or when the cover is too pale.
 */
@Composable
fun rememberCoverTint(path: String?): Color? {
    val context = LocalContext.current
    val tint by produceState<Color?>(initialValue = null, path) {
        value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(context.filesDir, path)
                    if (!file.exists()) return@runCatching null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = CoverDecoding.inSampleSize(bounds.outWidth, bounds.outHeight, 64)
                    }
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath, opts)
                        ?: return@runCatching null
                    val pixels = IntArray(bitmap.width * bitmap.height)
                    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                    bitmap.recycle()
                    averageCoverColor(pixels)
                }.getOrNull()
            }
        }
    }
    return tint
}
