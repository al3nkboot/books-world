package com.midroid5g.booksworld.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins the free-books catalogue contract: exactly 50 famous titles, 25
 * Arabic from Hindawi and 25 English from Standard Ebooks, grouped by
 * category, every link https on the source's own domain (the allowlist the
 * browser intent relies on), and a licence label on every card.
 */
class FreeBookCatalogTest {

    private val books = FreeBookCatalog.books

    @Test
    fun fiftyBooksSplitEvenlyByLanguage() {
        assertEquals(50, books.size)
        assertEquals(25, books.count { it.language == FreeBookLanguage.ARABIC })
        assertEquals(25, books.count { it.language == FreeBookLanguage.ENGLISH })
    }

    @Test
    fun everyCategoryHasBooksAndNoDuplicates() {
        val used = books.map { it.category }.toSet()
        assertTrue("expected at least 6 categories, got $used", used.size >= 6)
        assertEquals(books.size, books.map { it.url }.toSet().size)
        assertEquals(
            books.size,
            books.map { it.title.lowercase() to it.author.lowercase() }.toSet().size,
        )
    }

    @Test
    fun linksStayOnTheLicenceCheckedSources() {
        books.forEach { book ->
            assertTrue(book.url, book.url.startsWith("https://"))
            when (book.language) {
                FreeBookLanguage.ARABIC ->
                    assertTrue(book.url, book.url.startsWith("https://www.hindawi.org/books/"))
                FreeBookLanguage.ENGLISH ->
                    assertTrue(book.url, book.url.startsWith("https://standardebooks.org/ebooks/"))
            }
            assertTrue(book.title, book.title.isNotBlank())
            assertTrue(book.author, book.author.isNotBlank())
            assertTrue(book.license, book.license.isNotBlank())
            assertTrue(book.source, book.source.isNotBlank())
            assertTrue("${book.title} pages", book.pages >= 0)
        }
    }
}
