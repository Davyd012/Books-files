package org.examples.books_files.commons.core

object Fb2ChapterTitleFinder {
    private val sectionRegex = Regex(
        pattern = "<section\\b[^>]*>(.*?)</section>",
        options = setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )
    private val titleRegex = Regex(
        pattern = "<title\\b[^>]*>(.*?)</title>",
        options = setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )
    private val tagRegex = Regex("<[^>]+>")
    private val whitespaceRegex = Regex("\\s+")

    fun findChapterNumberWithTitle(fb2Text: String, title: String): Int? {
        val expectedTitle = normalizeTitle(title)

        sectionRegex.findAll(fb2Text).forEachIndexed { index, sectionMatch ->
            val chapterTitle = titleRegex.find(sectionMatch.groupValues[1])
                ?.groupValues
                ?.get(1)
                ?: return@forEachIndexed

            if (normalizeTitle(chapterTitle) == expectedTitle) {
                return index + 1
            }
        }

        return null
    }

    private fun normalizeTitle(title: String): String {
        return title
            .replace(tagRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()
    }
}
