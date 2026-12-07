package org.examples.books_files.commons.core

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.SAXParseException
import org.xml.sax.helpers.DefaultHandler
import java.io.StringReader
import java.io.StringWriter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

internal object Fb2ChapterEditor {
    private const val tapeSeparator = " \uF6E1 "
    private val nonReadingBodies = setOf("notes", "comments")

    sealed interface Result {
        data class Existing(val chapterNumber: Int) : Result
        data class Appended(val xml: String, val title: String, val verseCount: Int) : Result
    }

    fun update(xml: String, tapeText: String): Result {
        val document = parse(xml)
        val book = document.documentElement
        require(book.localName == "FictionBook") { "Not an FB2 document" }
        val body = readingBody(book) ?: throw IllegalArgumentException("No FB2 reading body")
        val title = tapeTitle(tapeText)
        require(title.isNotEmpty()) { "A chapter title is required" }

        Fb2ChapterTitleFinder.findInBody(body, title)?.let { return Result.Existing(it) }

        val verseText = tapeText.substringAfter(tapeSeparator, "").trim()
        require(verseText.isNotEmpty()) { "A new chapter must contain text" }
        val verses = splitVerses(verseText)
        val section = body.newChild("section")
        section.newChild("title").newChild("p").textContent = title
        verses.forEachIndexed { index, verse ->
            section.newChild("p").textContent = "${index + 1}. $verse"
        }

        val writer = StringWriter()
        TransformerFactory.newInstance().newTransformer().transform(DOMSource(document), StreamResult(writer))
        val output = writer.toString()
        // Check the serialized XML before the caller opens the selected document for writing.
        parse(output)
        return Result.Appended(output, title, verses.size)
    }

    internal fun tapeTitle(tapeText: String): String = tapeText.substringBefore(tapeSeparator).trim()

    internal fun readingBody(book: Element): Element? =
        book.children("body").firstOrNull { it.getAttribute("name") !in nonReadingBodies }

    internal fun parse(xml: String): Document {
        // FB2 does not need a DTD. Reject it before parser construction to avoid expansion,
        // even on Android XML factories that do not support disabling DTDs by feature.
        require(!xml.contains("<!DOCTYPE")) { "Document types are not supported in FB2" }
        val parser = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
        parser.setEntityResolver { _, _ -> throw SAXException("External XML entities are not allowed") }
        parser.setErrorHandler(object : DefaultHandler() {
            override fun error(e: SAXParseException) { throw e }
            override fun fatalError(e: SAXParseException) { throw e }
        })
        return parser.parse(InputSource(StringReader(xml.removePrefix("\uFEFF"))))
    }

    private fun splitVerses(text: String): List<String> {
        val verses = mutableListOf<String>()
        var start = 0
        var number = 2
        while (true) {
            val delimiter = " $number "
            val end = text.indexOf(delimiter, start)
            if (end < 0) {
                verses.add(text.substring(start).trim())
                break
            }
            verses.add(text.substring(start, end).trim())
            start = end + delimiter.length
            number++
        }
        require(verses.none(String::isBlank)) { "A verse cannot be empty" }
        return verses
    }
}

internal fun Element.children(name: String): Sequence<Element> = sequence {
    var node = firstChild
    while (node != null) {
        val current = node
        if (current is Element && current.localName == name && current.namespaceURI == namespaceURI) {
            yield(current)
        }
        node = current.nextSibling
    }
}

private fun Element.newChild(name: String): Element {
    val qualified = prefix?.let { "$it:$name" } ?: name
    return (if (namespaceURI == null) ownerDocument.createElement(name)
    else ownerDocument.createElementNS(namespaceURI, qualified)).also { appendChild(it) }
}
