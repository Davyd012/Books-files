package org.examples.books_files.commons.core

import android.content.Context
import android.net.Uri
import org.examples.books_files.commons.core.database.tape.Tape
import org.examples.books_files.commons.core.database.tape.TapeDao
import java.io.IOException

class TextUtils(private val tapesDao: TapeDao) {
    suspend fun modifyText(tapeText: String, context: Context, uri: Uri): String {
        val resolver = context.contentResolver
        val fileText = resolver.openInputStream(uri)?.use { it.readBytes().decodeToString(throwOnInvalidSequence = true) }
            ?: throw IOException("Could not read the selected FB2")
        return when (val edit = Fb2ChapterEditor.update(fileText, tapeText)) {
            is Fb2ChapterEditor.Result.Existing -> "Chapter ${edit.chapterNumber}"
            is Fb2ChapterEditor.Result.Appended -> {
                val output = resolver.openOutputStream(uri, "wt")
                    ?: throw IOException("Could not open the selected FB2 for writing")
                output.use { it.write(edit.xml.toByteArray(Charsets.UTF_8)) }
                tapesDao.upsert(Tape(name = edit.title, verses = edit.verseCount))
                edit.verseCount.toString()
            }
        }
    }
}
