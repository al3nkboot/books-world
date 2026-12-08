package com.midroid5g.booksworld.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/** Keeps book covers inside the app's private files directory. */
class CoverStore(private val context: Context) {

    private val dir: File
        get() = File(context.filesDir, DIR).apply { mkdirs() }

    fun pathFor(bookId: Long): String = "$DIR/$bookId.jpg"

    fun file(path: String): File = File(context.filesDir, path)

    fun exists(path: String?): Boolean = path != null && file(path).exists()

    fun read(path: String?): ByteArray? {
        if (path == null) return null
        val f = file(path)
        return if (f.exists()) f.readBytes() else null
    }

    fun clearAll() {
        dir.listFiles()?.forEach { it.delete() }
    }

    fun delete(path: String?) {
        if (path == null) return
        file(path).delete()
    }

    /** Copies an image picked or captured by the user into internal storage. */
    fun save(bookId: Long, uri: Uri): String? {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        return save(bookId, bytes)
    }

    fun save(bookId: Long, bytes: ByteArray): String? {
        val bitmap = decodeScaled(bytes) ?: return null
        val target = File(dir, "$bookId.jpg")
        FileOutputStream(target).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out) }
        bitmap.recycle()
        return "$DIR/$bookId.jpg"
    }

    private fun decodeScaled(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > MAX_SIDE || bounds.outHeight / sample > MAX_SIDE) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }

    private companion object {
        const val DIR = "covers"
        const val MAX_SIDE = 1024
    }
}
