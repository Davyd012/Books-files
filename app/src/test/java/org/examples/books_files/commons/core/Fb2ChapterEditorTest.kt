package org.examples.books_files.commons.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.xml.sax.SAXException

class Fb2ChapterEditorTest {
    private val namespace = "http://www.gribuser.ru/xml/fictionbook/2.0"
    private val separator = " \uF6E1 "

    @Test
    fun appendsChapter201InsideTheReadingBody() {
        val before = (1..200).joinToString("\n") {
            """<section id="chapter-$it"><title><p>Harbor $it</p></title><p>Marker $it</p></section>"""
        }
        val book = """<FictionBook xmlns="$namespace">
            <body>
                $before
            </body>
            <body name="notes"><section><title><p>Notes</p></title></section></body>
        </FictionBook>"""
        val result = Fb2ChapterEditor.update(
            book,
            "Harbor & Dusk <201>${separator}obsidian lighthouse 2 Second & <last>"
        ) as Fb2ChapterEditor.Result.Appended
        val root = Fb2ChapterEditor.parse(result.xml).documentElement
        val bodies = root.children("body").toList()
        val sections = bodies[0].children("section").toList()
        assertEquals(2, bodies.size)
        assertEquals(201, sections.size)
        assertEquals("chapter-200", sections[199].getAttribute("id"))
        assertEquals(1, bodies[1].children("section").count())
        val chapter = sections.last()
        assertEquals(namespace, chapter.namespaceURI)
        val title = chapter.children("title").single().children("p").single()
        assertEquals("Harbor & Dusk <201>", title.textContent)
        assertEquals(listOf("1. obsidian lighthouse", "2. Second & <last>"),
            chapter.children("p").map { it.textContent }.toList())
        assertEquals(2, result.verseCount)
        assertEquals(Fb2ChapterEditor.Result.Existing(201),
            Fb2ChapterEditor.update(result.xml, "Harbor & Dusk <201>${separator}different text"))
    }

    @Test
    fun preservesPrefixAndFindsEscapedTitlesWithoutTouchingNotes() {
        val book = """<fb:FictionBook xmlns:fb="$namespace">
            <fb:body name="notes"><fb:section><fb:title><fb:p>A &amp; B</fb:p></fb:title></fb:section></fb:body>
            <fb:body><fb:section><fb:title><fb:p>A &amp; B</fb:p><fb:p>at dawn</fb:p></fb:title></fb:section></fb:body>
        </fb:FictionBook>"""
        assertEquals(Fb2ChapterEditor.Result.Existing(1), Fb2ChapterEditor.update(book, "A & B at dawn"))
        val result = Fb2ChapterEditor.update(book, "A & B${separator}the second marker") as Fb2ChapterEditor.Result.Appended
        val root = Fb2ChapterEditor.parse(result.xml).documentElement
        val newSection = Fb2ChapterEditor.readingBody(root)!!.children("section").last()
        assertEquals("fb", newSection.prefix)
        assertEquals("A & B", newSection.children("title").single().children("p").single().textContent)
        assertEquals(2, Fb2ChapterTitleFinder.findChapterNumberWithTitle(result.xml, "A & B"))
    }

    @Test
    fun rejectsMalformedSourceBeforeReturningAnAppend() {
        assertThrows(SAXException::class.java) {
            Fb2ChapterEditor.update("<FictionBook><body></FictionBook>", "New${separator}Marker")
        }
    }

    @Test
    fun rejectsMissingChapterTextAndMissingReadingBody() {
        assertThrows(IllegalArgumentException::class.java) {
            Fb2ChapterEditor.update("<FictionBook><body/></FictionBook>", "New")
        }
        assertThrows(IllegalArgumentException::class.java) {
            Fb2ChapterEditor.update("<FictionBook><body name=\"notes\"/></FictionBook>", "New${separator}Marker")
        }
    }
}
