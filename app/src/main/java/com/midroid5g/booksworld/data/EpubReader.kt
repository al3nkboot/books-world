package com.midroid5g.booksworld.data

import java.io.File
import java.util.zip.ZipFile

/** One spine document of an EPUB, as plain paragraphs. */
data class EpubChapter(val title: String, val paragraphs: List<String>)

/**
 * Minimal EPUB text extractor: container.xml -> OPF -> spine, then each
 * XHTML document reduced to paragraphs. Pure JVM (zip + regex) so it is
 * unit-testable and needs no external library. Downloaded books are data,
 * never code: scripts and styles are stripped with the markup, zip entries
 * are read in memory only (nothing is extracted to disk, so no zip-slip),
 * and entry sizes are capped.
 */
object EpubReader {
    private const val MAX_ENTRY_BYTES = 8L * 1024 * 1024
    private const val MAX_CHAPTERS = 500

    fun read(file: File): List<EpubChapter> {
        ZipFile(file).use { zip ->
            val container = zip.readText("META-INF/container.xml")
                ?: throw IllegalStateException("not an epub: no container")
            val opfPath = Regex("""full-path="([^"]+)"""").find(container)?.groupValues?.get(1)
                ?: throw IllegalStateException("not an epub: no opf")
            val opf = zip.readText(opfPath) ?: throw IllegalStateException("not an epub: opf missing")
            val opfDir = opfPath.substringBeforeLast('/', "")

            val manifest = mutableMapOf<String, String>()
            Regex("""<item\b[^>]*>""").findAll(opf).forEach { item ->
                val id = Regex("""\bid="([^"]+)"""").find(item.value)?.groupValues?.get(1)
                val href = Regex("""\bhref="([^"]+)"""").find(item.value)?.groupValues?.get(1)
                if (id != null && href != null) manifest[id] = href
            }
            val spineIds = Regex("""<itemref\b[^>]*\bidref="([^"]+)"""")
                .findAll(opf).map { it.groupValues[1] }.toList()
            require(spineIds.isNotEmpty()) { "not an epub: empty spine" }

            val chapters = mutableListOf<EpubChapter>()
            for (id in spineIds.take(MAX_CHAPTERS)) {
                val href = manifest[id] ?: continue
                val path = resolve(opfDir, href.substringBefore('#'))
                val xhtml = zip.readText(path) ?: continue
                val paragraphs = extractParagraphs(xhtml)
                if (paragraphs.isEmpty()) continue
                chapters += EpubChapter(title = extractTitle(xhtml, paragraphs), paragraphs = paragraphs)
            }
            require(chapters.isNotEmpty()) { "not an epub: no readable chapters" }
            return chapters
        }
    }

    private fun ZipFile.readText(path: String): String? {
        val entry = getEntry(path) ?: entries().asSequence()
            .firstOrNull { it.name.equals(path, ignoreCase = true) } ?: return null
        if (entry.size > MAX_ENTRY_BYTES) return null
        return getInputStream(entry).use { it.readBytes() }.toString(Charsets.UTF_8)
    }

    private fun resolve(dir: String, href: String): String {
        val decoded = runCatching {
            java.net.URLDecoder.decode(href, "UTF-8")
        }.getOrDefault(href)
        val parts = mutableListOf<String>()
        (if (dir.isEmpty()) decoded else "$dir/$decoded").split('/').forEach { part ->
            when (part) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                else -> parts += part
            }
        }
        return parts.joinToString("/")
    }

    private fun extractTitle(xhtml: String, paragraphs: List<String>): String {
        val heading = Regex("""(?is)<h[1-3]\b[^>]*>(.*?)</h[1-3]>""")
            .find(xhtml)?.groupValues?.get(1)
        val title = heading?.let { stripTags(it) }?.takeIf { it.isNotBlank() }
            ?: paragraphs.firstOrNull().orEmpty()
        return title.take(80)
    }

    internal fun extractParagraphs(xhtml: String): List<String> {
        var body = xhtml
            .replace(Regex("""(?is)<script\b.*?</script>"""), " ")
            .replace(Regex("""(?is)<style\b.*?</style>"""), " ")
            .replace(Regex("""(?is)<head\b.*?</head>"""), " ")
        // Block boundaries become paragraph breaks before tags are stripped.
        body = body.replace(
            Regex("""(?i)</(p|div|h[1-6]|li|blockquote|section|article|tr)>|<br\s*/?>"""),
            "\n\n",
        )
        return stripTags(body, keepBreaks = true)
            .split(Regex("""\n{2,}"""))
            .map { it.replace(Regex("""[ \t]+"""), " ").trim() }
            .filter { it.isNotBlank() }
    }

    private fun stripTags(html: String, keepBreaks: Boolean = false): String {
        val noTags = html.replace(Regex("""<[^>]+>"""), if (keepBreaks) "" else " ")
        return decodeEntities(noTags)
    }

    private fun decodeEntities(text: String): String {
        var result = text
            .replace("&nbsp;", " ")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&hellip;", "…")
        result = Regex("""&#(\d+);""").replace(result) { match ->
            match.groupValues[1].toIntOrNull()?.let { Character.toString(it) } ?: match.value
        }
        result = Regex("""&#x([0-9a-fA-F]+);""").replace(result) { match ->
            match.groupValues[1].toIntOrNull(16)?.let { Character.toString(it) } ?: match.value
        }
        return result.replace("&amp;", "&")
    }
}
