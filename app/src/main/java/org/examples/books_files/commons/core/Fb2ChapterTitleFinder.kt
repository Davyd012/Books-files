package org.examples.books_files.commons.core

import org.w3c.dom.Element
import org.xml.sax.SAXException

object Fb2ChapterTitleFinder {
    private val whitespace = Regex("\\s+")

    fun findChapterNumberWithTitle(fb2Text: String, title: String): Int? {
        val root = try {
            Fb2ChapterEditor.parse(fb2Text).documentElement
        } catch (_: SAXException) {
            return null
        } catch (_: IllegalArgumentException) {
            return null
        }
        val body = if (root.localName == "body") root else Fb2ChapterEditor.readingBody(root)
        return body?.let { findInBody(it, title) }
    }

    internal fun findInBody(body: Element, title: String): Int? =
        findMatchingSection(body, title)?.let { it.index + 1 }

    internal fun findMatchingSection(body: Element, title: String): IndexedValue<Element>? {
        val expected = normalize(title)
        if (expected.isEmpty()) return null
        return sections(body).withIndex().firstOrNull { (_, section) ->
            // Older BooksFiles output used <section><p><title>…</title></p>.
            val heading = section.children("title").firstOrNull()
                ?: section.children("p").firstOrNull()?.children("title")?.firstOrNull()
            heading != null && normalize(
                heading.children("p").map { it.textContent }.toList()
                    .takeIf { it.isNotEmpty() }?.joinToString(" ") ?: heading.textContent
            ) == expected
        }
    }

    private fun sections(parent: Element): Sequence<Element> = sequence {
        val stack = ArrayDeque<Iterator<Element>>()
        stack.addLast(parent.children("section").iterator())
        while (stack.isNotEmpty()) {
            val level = stack.last()
            if (level.hasNext()) {
                val section = level.next()
                yield(section)
                stack.addLast(section.children("section").iterator())
            } else {
                stack.removeLast()
            }
        }
    }

    private fun normalize(text: String): String = text.replace(whitespace, " ").trim()
}
