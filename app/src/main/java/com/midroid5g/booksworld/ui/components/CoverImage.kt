package com.midroid5g.booksworld.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.data.CoverDecoding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val MAX_SIDE = 512

private fun decodeCoverFile(file: File): Bitmap? {
    if (!file.exists()) return null
    val path = file.absolutePath
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val opts = BitmapFactory.Options().apply {
        inSampleSize = CoverDecoding.inSampleSize(bounds.outWidth, bounds.outHeight, MAX_SIDE)
    }
    return BitmapFactory.decodeFile(path, opts)
}

private fun decodeCoverUri(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val opts = BitmapFactory.Options().apply {
        inSampleSize = CoverDecoding.inSampleSize(bounds.outWidth, bounds.outHeight, MAX_SIDE)
    }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
}

/** Shows a book cover either from the app's internal path or from a freshly picked uri. */
@Composable
fun CoverImage(
    modifier: Modifier = Modifier,
    path: String? = null,
    uri: Uri? = null,
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, path, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val decoded = when {
                    uri != null -> decodeCoverUri(context, uri)
                    path != null -> decodeCoverFile(File(context.filesDir, path))
                    else -> null
                }
                decoded?.asImageBitmap()
            }.getOrNull()
        }
    }
    val image = bitmap
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            BookGlyph(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .semantics { contentDescription?.let { this.contentDescription = it } },
            )
        }
    }
}

/** Simple open-book glyph; material-icons-extended is not a dependency. */
@Composable
fun BookGlyph(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.045f)
        val left = Path().apply {
            moveTo(w * 0.5f, h * 0.28f)
            cubicTo(w * 0.36f, h * 0.18f, w * 0.18f, h * 0.16f, w * 0.08f, h * 0.20f)
            lineTo(w * 0.08f, h * 0.80f)
            cubicTo(w * 0.18f, h * 0.76f, w * 0.36f, h * 0.78f, w * 0.5f, h * 0.88f)
            close()
        }
        val right = Path().apply {
            moveTo(w * 0.5f, h * 0.28f)
            cubicTo(w * 0.64f, h * 0.18f, w * 0.82f, h * 0.16f, w * 0.92f, h * 0.20f)
            lineTo(w * 0.92f, h * 0.80f)
            cubicTo(w * 0.82f, h * 0.76f, w * 0.64f, h * 0.78f, w * 0.5f, h * 0.88f)
            close()
        }
        drawPath(left, color, style = stroke)
        drawPath(right, color, style = stroke)
        drawLine(color, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.5f, h * 0.88f), strokeWidth = w * 0.045f)
    }
}
