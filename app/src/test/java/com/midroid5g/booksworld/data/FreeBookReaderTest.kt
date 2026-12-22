package com.midroid5g.booksworld.data

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import java.nio.file.Files
import org.junit.Test

/**
 * Pins the in-app reader contract: download URLs derive only to the two
 * allowlisted sources over HTTPS, and a synthetic EPUB parses into chapters
 * with scripts stripped.
 */
class FreeBookReaderTest {

    @Test
    fun downloadUrlsStayOnAllowlistedHosts() {
        FreeBookCatalog.books.forEach { book ->
            val epub = FreeBookFiles.epubUrl(book)
            assertTrue(epub, FreeBookFiles.isAllowed(epub))
            assertTrue(epub, epub.endsWith(".epub"))
            when (book.language) {
                FreeBookLanguage.ARABIC -> {
                    assertTrue(epub, epub.startsWith("https://downloads.hindawi.org/books/"))
                    val pdf = FreeBookFiles.pdfUrl(book)!!
                    assertTrue(pdf, FreeBookFiles.isAllowed(pdf) && pdf.endsWith(".pdf"))
                }
                FreeBookLanguage.ENGLISH -> {
                    assertTrue(epub, epub.startsWith("https://standardebooks.org/ebooks/"))
                    assertTrue(epub, "/downloads/" in epub)
                    assertEquals(null, FreeBookFiles.pdfUrl(book))
                }
            }
        }
    }

    @Test
    fun knownDownloadUrls() {
        val zaynab = FreeBookCatalog.books.first { it.title == "زينب" }
        assertEquals(
            "https://downloads.hindawi.org/books/28493759.epub",
            FreeBookFiles.epubUrl(zaynab),
        )
        val pride = FreeBookCatalog.books.first { it.title == "Pride and Prejudice" }
        assertEquals(
            "https://standardebooks.org/ebooks/jane-austen/pride-and-prejudice" +
                "/downloads/jane-austen_pride-and-prejudice.epub",
            FreeBookFiles.epubUrl(pride),
        )
        val meditations = FreeBookCatalog.books.first { it.title == "Meditations" }
        assertEquals(
            "https://standardebooks.org/ebooks/marcus-aurelius/meditations/george-long" +
                "/downloads/marcus-aurelius_meditations_george-long.epub",
            FreeBookFiles.epubUrl(meditations),
        )
    }

    @Test
    fun allowlistRejectsOtherHostsAndHttp() {
        assertFalse(FreeBookFiles.isAllowed("https://evil.example/books/1.epub"))
        assertFalse(FreeBookFiles.isAllowed("http://downloads.hindawi.org/books/1.epub"))
        assertFalse(FreeBookFiles.isAllowed("https://hindawi.org.evil.example/books/1.epub"))
        assertTrue(FreeBookFiles.isAllowed("https://downloads.hindawi.org/books/1.epub"))
    }

    @Test
    fun manifestDeclaresOnlyInternetForDownloads() {
        // Permission matching: INTERNET is the only network permission the
        // reader adds; the stripped WorkManager ones stay tools:node=remove.
        val manifest = listOf(
            File("src/main/AndroidManifest.xml"),
            File("app/src/main/AndroidManifest.xml"),
        ).first { it.isFile }.readText()
        val declared = Regex("<uses-permission[^>]*/>")
            .findAll(manifest)
            .map { it.value }
            .filterNot { "tools:node=\"remove\"" in it }
            .mapNotNull {
                Regex("android\\.permission\\.([A-Z_]+)").find(it)?.groupValues?.get(1)
            }
            .toList()
        assertEquals(1, declared.count { it == "INTERNET" })
        assertFalse("ACCESS_NETWORK_STATE" in declared)
    }

    @Test
    fun readingPositionCarriesUpdatedAt() {
        val dir = Files.createTempDirectory("reader-pos").toFile()
        try {
            val book = FreeBookCatalog.books.first()
            FreeBookFiles.savePosition(dir, book, 3, 7, updatedAt = 1_700_000_000_000L)
            assertEquals(3 to 7, FreeBookFiles.loadPosition(dir, book))
            assertEquals(1_700_000_000_000L, FreeBookFiles.loadPositionUpdatedAt(dir, book))
            FreeBookFiles.savePosition(dir, book, 4, 0, updatedAt = 1_700_000_100_000L)
            assertEquals(4 to 0, FreeBookFiles.loadPosition(dir, book))
            assertEquals(1_700_000_100_000L, FreeBookFiles.loadPositionUpdatedAt(dir, book))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun syntheticEpubParsesIntoChapters() {
        val file = File.createTempFile("test", ".epub")
        try {
            ZipOutputStream(file.outputStream()).use { zip ->
                fun entry(name: String, content: String) {
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(content.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
                entry(
                    "META-INF/container.xml",
                    """<?xml version="1.0"?><container><rootfiles>
                       <rootfile full-path="OEBPS/content.opf"/></rootfiles></container>""",
                )
                entry(
                    "OEBPS/content.opf",
                    """<package><manifest>
                       <item id="c1" href="ch1.xhtml" media-type="application/xhtml+xml"/>
                       <item id="c2" href="ch2.xhtml" media-type="application/xhtml+xml"/>
                       </manifest><spine><itemref idref="c1"/><itemref idref="c2"/></spine></package>""",
                )
                entry(
                    "OEBPS/ch1.xhtml",
                    """<html><head><title>x</title><style>p{}</style></head><body>
                       <h1>الفصل الأول</h1><p>فقرة أولى &amp; ثانية.</p>
                       <script>alert(1)</script><p>فقرة أخيرة.</p></body></html>""",
                )
                entry(
                    "OEBPS/ch2.xhtml",
                    "<html><body><h1>Chapter Two</h1><p>Hello &#8212; world.</p></body></html>",
                )
            }
            val chapters = EpubReader.read(file)
            assertEquals(2, chapters.size)
            assertEquals("الفصل الأول", chapters[0].title)
            assertTrue(chapters[0].paragraphs.any { "فقرة أولى & ثانية" in it })
            assertTrue(chapters[0].paragraphs.none { "alert" in it })
            assertEquals("Chapter Two", chapters[1].title)
            assertTrue(chapters[1].paragraphs.any { "Hello — world" in it })
        } finally {
            file.delete()
        }
    }
}
