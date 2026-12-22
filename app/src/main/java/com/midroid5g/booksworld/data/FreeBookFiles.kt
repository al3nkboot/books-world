package com.midroid5g.booksworld.data

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Downloading and storing the free-books catalogue files.
 *
 * Security rules (fixed security checklist, 2026-12-22): HTTPS only, host
 * allowlist pinned to the two catalogue sources (checked again on every
 * redirect hop), size cap, magic-byte verification, files kept in the app's
 * private storage, and a downloaded file is only ever parsed as a book —
 * never executed. The catalogue itself is hard-coded, so no user-supplied
 * URL ever reaches the downloader.
 */
object FreeBookFiles {
    val allowedHosts = setOf("downloads.hindawi.org", "www.hindawi.org", "standardebooks.org")

    private const val MAX_BYTES = 60L * 1024 * 1024
    private const val MAX_REDIRECTS = 5

    /** Stable storage key for a catalogue entry. */
    fun key(book: FreeBook): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(book.url.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    /**
     * Direct file URL for a catalogue entry, derived from its source page:
     * Hindawi serves https://downloads.hindawi.org/books/{id}.epub (and .pdf),
     * Standard Ebooks serves {page}/downloads/{author}_{title}[_{translator}].epub.
     */
    fun epubUrl(book: FreeBook): String = when (book.language) {
        FreeBookLanguage.ARABIC -> "https://downloads.hindawi.org/books/${hindawiId(book)}.epub"
        FreeBookLanguage.ENGLISH -> {
            val slug = book.url.trimEnd('/').substringAfter("/ebooks/").replace('/', '_')
            book.url.trimEnd('/') + "/downloads/" + slug + ".epub"
        }
    }

    /** PDF fallback (Hindawi only; Standard Ebooks catalogue entries are EPUB). */
    fun pdfUrl(book: FreeBook): String? = when (book.language) {
        FreeBookLanguage.ARABIC -> "https://downloads.hindawi.org/books/${hindawiId(book)}.pdf"
        FreeBookLanguage.ENGLISH -> null
    }

    private fun hindawiId(book: FreeBook): String =
        book.url.trimEnd('/').substringAfterLast('/')

    fun isAllowed(url: String): Boolean = runCatching {
        val parsed = URL(url)
        parsed.protocol == "https" && parsed.host.lowercase() in allowedHosts
    }.getOrDefault(false)

    fun dir(filesDir: File): File = File(filesDir, "freebooks").apply { mkdirs() }

    fun downloadedFile(filesDir: File, book: FreeBook): File? {
        val epub = File(dir(filesDir), key(book) + ".epub")
        if (epub.isFile && epub.length() > 0) return epub
        val pdf = File(dir(filesDir), key(book) + ".pdf")
        if (pdf.isFile && pdf.length() > 0) return pdf
        return null
    }

    fun delete(filesDir: File, book: FreeBook) {
        File(dir(filesDir), key(book) + ".epub").delete()
        File(dir(filesDir), key(book) + ".pdf").delete()
        File(dir(filesDir), key(book) + ".pos").delete()
    }

    /**
     * Reader position: "chapter:paragraph:updatedAt" for EPUB,
     * "page:0:updatedAt" for PDF. The updatedAt stamp (epoch millis) is
     * refreshed on every save; older two-field files still load.
     */
    fun savePosition(
        filesDir: File,
        book: FreeBook,
        chapter: Int,
        paragraph: Int,
        updatedAt: Long = System.currentTimeMillis(),
    ) {
        runCatching {
            File(dir(filesDir), key(book) + ".pos")
                .writeText("$chapter:$paragraph:$updatedAt")
        }
    }

    fun loadPosition(filesDir: File, book: FreeBook): Pair<Int, Int> = runCatching {
        val parts = File(dir(filesDir), key(book) + ".pos").readText().trim().split(":")
        (parts[0].toInt() to parts[1].toInt())
    }.getOrDefault(0 to 0)

    /** Epoch millis of the last position save, or 0 for legacy/absent files. */
    fun loadPositionUpdatedAt(filesDir: File, book: FreeBook): Long = runCatching {
        File(dir(filesDir), key(book) + ".pos").readText().trim()
            .split(":").getOrNull(2)?.toLong() ?: 0L
    }.getOrDefault(0L)

    /**
     * Downloads the book (EPUB first, PDF fallback for Hindawi) into private
     * storage. Blocking; call from an IO dispatcher. [onProgress] receives
     * 0f..1f when the server reports a length, else -1f.
     */
    fun download(filesDir: File, book: FreeBook, onProgress: (Float) -> Unit): File {
        downloadedFile(filesDir, book)?.let { return it }
        val attempts = listOfNotNull(epubUrl(book) to "epub", pdfUrl(book)?.let { it to "pdf" })
        var lastError: Exception? = null
        for ((url, ext) in attempts) {
            try {
                val target = File(dir(filesDir), key(book) + "." + ext)
                fetch(url, target, ext, onProgress)
                return target
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("download failed")
    }

    private fun fetch(startUrl: String, target: File, ext: String, onProgress: (Float) -> Unit) {
        var url = startUrl
        repeat(MAX_REDIRECTS + 1) {
            require(isAllowed(url)) { "host not allowed: $url" }
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 20_000
            conn.readTimeout = 60_000
            conn.setRequestProperty("User-Agent", "BooksWorld/1.2.1 (Android)")
            try {
                when (conn.responseCode) {
                    in 300..399 -> {
                        val location = conn.getHeaderField("Location")
                            ?: throw IllegalStateException("redirect without location")
                        url = URL(URL(url), location).toString()
                    }
                    200 -> {
                        val total = conn.contentLengthLong
                        require(total <= MAX_BYTES) { "file too large" }
                        val tmp = File(target.parentFile, target.name + ".part")
                        try {
                            conn.inputStream.use { input ->
                                tmp.outputStream().use { output ->
                                    val buffer = ByteArray(64 * 1024)
                                    var done = 0L
                                    while (true) {
                                        val read = input.read(buffer)
                                        if (read < 0) break
                                        done += read
                                        require(done <= MAX_BYTES) { "file too large" }
                                        output.write(buffer, 0, read)
                                        onProgress(if (total > 0) done.toFloat() / total else -1f)
                                    }
                                }
                            }
                            verifyMagic(tmp, ext)
                            if (!tmp.renameTo(target)) {
                                tmp.copyTo(target, overwrite = true)
                                tmp.delete()
                            }
                        } catch (e: Exception) {
                            tmp.delete()
                            throw e
                        }
                        return
                    }
                    else -> throw IllegalStateException("HTTP ${conn.responseCode}")
                }
            } finally {
                conn.disconnect()
            }
        }
        throw IllegalStateException("too many redirects")
    }

    private fun verifyMagic(file: File, ext: String) {
        val head = ByteArray(5)
        file.inputStream().use { it.read(head) }
        val ok = when (ext) {
            "epub" -> head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte()
            "pdf" -> String(head, Charsets.US_ASCII) == "%PDF-"
            else -> false
        }
        require(ok) { "unexpected file content" }
    }
}
