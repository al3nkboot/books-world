package com.midroid5g.booksworld.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    }
}
