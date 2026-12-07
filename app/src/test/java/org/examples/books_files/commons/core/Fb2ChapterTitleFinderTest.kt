package org.examples.books_files.commons.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Fb2ChapterTitleFinderTest {

    @Test
    fun findsTitleInFirstChapter() {
        val fb2Text = """
            <body>
                <section><title><p>First Sermon</p></title></section>
                <section><title><p>Second Sermon</p></title></section>
            </body>
        """.trimIndent()

        assertEquals(1, Fb2ChapterTitleFinder.findChapterNumberWithTitle(fb2Text, "First Sermon"))
    }

    @Test
    fun findsTitleInLaterChapter() {
        val fb2Text = """
            <body>
                <section><title><p>First Sermon</p></title></section>
                <section><title><p>Second Sermon</p></title></section>
                <section><title><p>Third Sermon</p></title></section>
            </body>
        """.trimIndent()

        assertEquals(3, Fb2ChapterTitleFinder.findChapterNumberWithTitle(fb2Text, "Third Sermon"))
    }

    @Test
    fun handlesNormalFb2TitleShape() {
        val fb2Text = """
            <body>
                <section><title><p>Normal Title</p></title><p>Text</p></section>
            </body>
        """.trimIndent()

        assertEquals(1, Fb2ChapterTitleFinder.findChapterNumberWithTitle(fb2Text, "Normal Title"))
    }

    @Test
    fun handlesGeneratedTitleShape() {
        val fb2Text = """
            <body>
                <section><p><title>Generated Title</title></p><p>1. Text</p></section>
            </body>
        """.trimIndent()

        assertEquals(1, Fb2ChapterTitleFinder.findChapterNumberWithTitle(fb2Text, "Generated Title"))
    }

    @Test
    fun ignoresWhitespaceDifferencesAroundTitleText() {
        val fb2Text = """
            <body>
                <section><title><p>
                    Title    With
                    Spacing
                </p></title></section>
            </body>
        """.trimIndent()

        assertEquals(1, Fb2ChapterTitleFinder.findChapterNumberWithTitle(fb2Text, "Title With Spacing"))
    }

    @Test
    fun returnsNullForMissingTitle() {
        val fb2Text = """
            <body>
                <section><title><p>Existing Title</p></title></section>
            </body>
        """.trimIndent()

        assertNull(Fb2ChapterTitleFinder.findChapterNumberWithTitle(fb2Text, "Missing Title"))
    }
}
