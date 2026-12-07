package org.examples.books_files.commons.core

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import org.examples.books_files.commons.core.database.tape.Tape
import org.examples.books_files.commons.core.database.tape.TapeDao
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream

data class TapeAnalysis(val title: String, val verses: Int, val formattedBody: String)

sealed interface TextModificationResult {
    data class Saved(val verses: Int) : TextModificationResult
    data class AlreadyPresent(val chapter: Int) : TextModificationResult
    data class HistoryFailed(val verses: Int) : TextModificationResult
}

class TextUtils(
    private val tapesDao: TapeDao,
) {

    fun analyzeTape(tapeText: String): TapeAnalysis? {
        val separator = Regex("\\s*\uF6E1\\s*").find(tapeText) ?: return null
        val title = tapeText.substring(0, separator.range.first).trim()
        val body = tapeText.substring(separator.range.last + 1).trimStart()
        if (title.isBlank() || body.isBlank()) return null

        val formatted = StringBuilder("1. ").append(body)
        var previous = 0
        var verses = 1
        var expected = 2
        while (expected > 0) {
            val marker = Regex("(?<!\\S)$expected(?!\\S)")
            val found = marker.find(formatted, previous) ?: break
            formatted.replace(
                found.range.first,
                found.range.last + 1,
                "\n</p>\n<p>\n$expected. ",
            )
            previous = found.range.first + "\n</p>\n<p>\n$expected. ".length
            verses = expected
            if (expected == Int.MAX_VALUE) break
            expected++
        }
        formatted.append("\n</p>")
        return TapeAnalysis(title, verses, formatted.toString())
    }

    suspend fun modifyText(tapeText: String, context: Context, uri: Uri): TextModificationResult {
        val analysis = analyzeTape(tapeText)
            ?: throw IllegalArgumentException("Tape title or numbered body could not be recognized")
        val fileText = readTextFromUri(context, uri)
        val existingChapterNumber = Fb2ChapterTitleFinder.findChapterNumberWithTitle(fileText, analysis.title)
        if (existingChapterNumber != null) {
            return TextModificationResult.AlreadyPresent(existingChapterNumber)
        }

        val fromFile = fileText
            .replace("</section>\n</body>", "</section>\n")
            .replace("\n\n", "\n")
        val result = "$fromFile<section>\n<p>\n<title>${analysis.title}\n</title>\n</p>\n<p>\n${analysis.formattedBody}\n</section>\n</body>"

        rewriteContent(context = context, uri = uri, text = result)
        return try {
            tapesDao.upsert(Tape(name = analysis.title, verses = analysis.verses))
            TextModificationResult.Saved(analysis.verses)
        } catch (_: Exception) {
            TextModificationResult.HistoryFailed(analysis.verses)
        }
    }

    @SuppressLint("Recycle")
    private fun rewriteContent(context: Context, uri: Uri, text: String) {
        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("The selected FB2 file could not be opened for writing")
        output.use { stream: OutputStream ->
            stream.write(text.toByteArray(Charsets.UTF_8))
            stream.flush()
        }
    }

    private fun readTextFromUri(context: Context, uri: Uri): String {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("The selected FB2 file could not be opened for reading")
        return input.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                buildString {
                    var line = reader.readLine()
                    while (line != null) {
                        append(line).append('\n')
                        line = reader.readLine()
                    }
                }
            }
        }
    }
}
