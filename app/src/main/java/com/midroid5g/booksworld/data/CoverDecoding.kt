package com.midroid5g.booksworld.data

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Pure helpers for decoding covers without depending on android.graphics. */
object CoverDecoding {

    /** Refuses oversized source images (e.g. huge camera captures) before decoding. */
    const val MAX_FILE_BYTES = 32 * 1024 * 1024

    private const val INITIAL_BUFFER = 64 * 1024

    /** Largest power-of-two sample that keeps both sides within [maxSide]. */
    fun inSampleSize(width: Int, height: Int, maxSide: Int): Int {
        if (width <= 0 || height <= 0 || maxSide <= 0) return 1
        var sample = 1
        while (width / sample > maxSide || height / sample > maxSide) sample *= 2
        return sample
    }

    /** Reads at most [maxBytes] from [input]; returns null as soon as the cap is crossed. */
    fun readLimited(input: InputStream, maxBytes: Int = MAX_FILE_BYTES): ByteArray? {
        if (maxBytes <= 0) return null
        val out = ByteArrayOutputStream(minOf(maxBytes, INITIAL_BUFFER))
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            if (read > maxBytes - total) return null
            total += read
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }
}
