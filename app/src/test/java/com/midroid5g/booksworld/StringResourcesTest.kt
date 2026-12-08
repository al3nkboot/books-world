package com.midroid5g.booksworld

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Keeps the English and Arabic resources in step without a device. */
class StringResourcesTest {

    private val resDir: File = run {
        var dir: File? = File(System.getProperty("user.dir") ?: ".")
        while (dir != null && !File(dir, "src/main/res").isDirectory) dir = dir.parentFile
        File(checkNotNull(dir), "src/main/res")
    }

    private fun parse(file: File): Element {
        val factory = DocumentBuilderFactory.newInstance()
        return factory.newDocumentBuilder().parse(file).documentElement
    }

    private fun specifiers(text: String): Set<String> =
        Regex("%(\\d+\\$)?([a-zA-Z])").findAll(text)
            .map { it.value }
            .filter { it != "%%" }
            .toSet()

    private class Entry(val name: String, val specifiers: MutableSet<String> = mutableSetOf())

    private fun readEntries(file: File): Pair<Map<String, Entry>, Map<String, Entry>> {
        val root = parse(file)
        val strings = mutableMapOf<String, Entry>()
        val plurals = mutableMapOf<String, Entry>()

        val stringNodes = root.getElementsByTagName("string")
        for (index in 0 until stringNodes.length) {
            val element = stringNodes.item(index) as Element
            val entry = Entry(element.getAttribute("name"))
            entry.specifiers += specifiers(element.textContent)
            strings[entry.name] = entry
        }

        val pluralNodes = root.getElementsByTagName("plurals")
        for (index in 0 until pluralNodes.length) {
            val element = pluralNodes.item(index) as Element
            val entry = Entry(element.getAttribute("name"))
            val items = element.getElementsByTagName("item")
            for (itemIndex in 0 until items.length) {
                val item = items.item(itemIndex) as Element
                entry.specifiers += specifiers(item.textContent)
            }
            plurals[entry.name] = entry
        }
        return strings to plurals
    }

    private fun arabicPluralQuantities(file: File): Map<String, Set<String>> {
        val root = parse(file)
        val result = mutableMapOf<String, Set<String>>()
        val pluralNodes = root.getElementsByTagName("plurals")
        for (index in 0 until pluralNodes.length) {
            val element = pluralNodes.item(index) as Element
            val quantities = mutableSetOf<String>()
            val items = element.getElementsByTagName("item")
            for (itemIndex in 0 until items.length) {
                quantities += (items.item(itemIndex) as Element).getAttribute("quantity")
            }
            result[element.getAttribute("name")] = quantities
        }
        return result
    }

    @Test
    fun englishAndArabicDeclareTheSameKeys() {
        val (englishStrings, englishPlurals) = readEntries(File(resDir, "values/strings.xml"))
        val (arabicStrings, arabicPlurals) = readEntries(File(resDir, "values-ar/strings.xml"))

        assertEquals(
            englishStrings.keys.sorted(),
            arabicStrings.keys.sorted(),
        )
        assertEquals(
            englishPlurals.keys.sorted(),
            arabicPlurals.keys.sorted(),
        )
    }

    @Test
    fun formatSpecifiersMatchBetweenLanguages() {
        val (englishStrings, englishPlurals) = readEntries(File(resDir, "values/strings.xml"))
        val (arabicStrings, arabicPlurals) = readEntries(File(resDir, "values-ar/strings.xml"))

        englishStrings.forEach { (name, entry) ->
            assertEquals(
                "specifiers differ for $name",
                entry.specifiers,
                arabicStrings.getValue(name).specifiers,
            )
        }
        englishPlurals.forEach { (name, entry) ->
            assertEquals(
                "plural specifiers differ for $name",
                entry.specifiers,
                arabicPlurals.getValue(name).specifiers,
            )
        }
    }

    @Test
    fun everyArabicPluralHasAllSixQuantities() {
        val quantities = arabicPluralQuantities(File(resDir, "values-ar/strings.xml"))
        assertTrue(quantities.isNotEmpty())
        val expected = setOf("zero", "one", "two", "few", "many", "other")
        quantities.forEach { (name, actual) ->
            assertEquals("missing CLDR quantities for $name", expected, actual)
        }
    }
}
