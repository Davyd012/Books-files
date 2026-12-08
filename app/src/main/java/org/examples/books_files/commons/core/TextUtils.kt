package org.examples.books_files.commons.core

import android.content.Context
import android.net.Uri
import org.examples.books_files.commons.core.database.tape.Tape
import org.examples.books_files.commons.core.database.tape.TapeDao
import java.io.IOException

sealed interface TextModificationResult {
    data class Saved(val verses: Int) : TextModificationResult
    data class AlreadyPresent(val chapter: Int) : TextModificationResult
    data class HistoryFailed(val verses: Int) : TextModificationResult
}

class TextUtils(private val tapesDao: TapeDao) {
    fun analyzeTape(tapeText: String): TapeAnalysis? {
        val separator = " \uF6E1 "
        if (!tapeText.contains(separator)) return null
        val title = Fb2ChapterEditor.tapeTitle(tapeText)
        val verses = tapeText.substringAfter(separator).trim()
        if (title.isBlank() || verses.isBlank()) return null
        val count = 1 + Regex(" (?=\\d+ )").findAll(verses).count()
        return TapeAnalysis(title, count)
    }

    suspend fun modifyText(tapeText: String, context: Context, uri: Uri): TextModificationResult {
        val resolver = context.contentResolver
        val xml = resolver.openInputStream(uri)?.use {
            it.readBytes().decodeToString(throwOnInvalidSequence = true)
        } ?: throw IOException("Could not read the selected FB2")
        return when (val result = Fb2ChapterEditor.update(xml, tapeText)) {
            is Fb2ChapterEditor.Result.Existing -> TextModificationResult.AlreadyPresent(result.chapterNumber)
            is Fb2ChapterEditor.Result.Appended -> {
                val output = resolver.openOutputStream(uri, "wt")
                    ?: throw IOException("Could not open the selected FB2 for writing")
                output.use { it.write(result.xml.toByteArray(Charsets.UTF_8)) }
                try {
                    tapesDao.upsert(Tape(name = result.title, verses = result.verseCount))
                    TextModificationResult.Saved(result.verseCount)
                } catch (_: Exception) {
                    TextModificationResult.HistoryFailed(result.verseCount)
                }
            }
        }
    }
}

data class TapeAnalysis(val title: String, val verses: Int)
