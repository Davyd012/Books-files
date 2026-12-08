package org.examples.books_files.commons.core

internal object Fb2ChapterSearchPhrase {
    private val versePrefix = Regex("^\\s*\\d+\\.\\s+")
    private val whitespace = Regex("\\s+")

    /** Use the same chapter match as Start, including nested and legacy chapters. */
    fun find(bookXml: String, title: String): String? {
        val book = Fb2ChapterEditor.parse(bookXml).documentElement
        val body = Fb2ChapterEditor.readingBody(book) ?: return null
        val chapter = Fb2ChapterTitleFinder.findMatchingSection(body, title)?.value ?: return null

        return chapter.children("p")
            // An older BooksFiles heading can be wrapped in a paragraph.
            .filter { it.children("title").none() }
            .map { it.textContent.replace(versePrefix, "").trim() }
            .firstOrNull { it.isNotBlank() }
            ?.split(whitespace, limit = 8)
            ?.take(7)
            ?.joinToString(" ")
            ?.trimEnd('.', ',', ';', ':', '!', '?')
            ?.takeIf { it.any(Char::isLetterOrDigit) }
            ?: title.trim().takeIf(String::isNotEmpty)
    }
}
