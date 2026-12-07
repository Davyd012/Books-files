package org.examples.books_files.commons.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Fb2ChapterSearchPhraseTest {
    private fun book(sections: String) =
        """<FictionBook xmlns="http://www.gribuser.ru/xml/fictionbook/2.0"><body>$sections</body></FictionBook>"""

    @Test
    fun matchesExactNestedTitleAndUsesFirstSevenWords() {
        val xml = book("""
            <section><title><p>Harbor at Dusk Again</p></title><p>This is the decoy opening.</p>
              <section><title><p>Harbor at</p><p>Dusk</p></title>
                <p>Amber <emphasis>compass</emphasis> waits beside the copper lantern. More words.</p>
              </section>
            </section>
        """)
        assertEquals("Amber compass waits beside the copper lantern", Fb2ChapterSearchPhrase.find(xml, "Harbor at Dusk"))
    }

    @Test
    fun ignoresLegacyHeadingAndRemovesVerseNumber() {
        val xml = book("""
            <section><p><title>Harbor</title></p><p>1. Obsidian lighthouse glows beyond the saffron jetty.</p></section>
        """)
        assertEquals("Obsidian lighthouse glows beyond the saffron jetty", Fb2ChapterSearchPhrase.find(xml, "Harbor"))
    }

    @Test
    fun usesTitleWhenChapterHasNoBodyParagraph() {
        val xml = book("<section><title><p>Harbor</p></title></section>")
        assertEquals("Harbor", Fb2ChapterSearchPhrase.find(xml, "Harbor"))
    }

    @Test
    fun doesNotCopyPhraseFromSimilarChapter() {
        val xml = book("<section><title><p>Harbor Again</p></title><p>Wrong opening.</p></section>")
        assertNull(Fb2ChapterSearchPhrase.find(xml, "Harbor"))
    }

    @Test
    fun findsFreshlyAppendedChapterThroughTheSameParser() {
        val xml = book("<section><title><p>Harbor</p></title><p>Old opening.</p></section>")
        val appended = Fb2ChapterEditor.update(xml, "Harbor Again \uF6E1 Slate ships await the morning bell.") as Fb2ChapterEditor.Result.Appended
        assertEquals("Slate ships await the morning bell", Fb2ChapterSearchPhrase.find(appended.xml, "Harbor Again"))
    }
}
