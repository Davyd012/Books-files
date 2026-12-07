package org.examples.books_files.commons.core

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import org.examples.books_files.commons.core.database.tape.Tape
import org.examples.books_files.commons.core.database.tape.TapeDao
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream

class TextUtils(
    private val tapesDao: TapeDao,
) {

    suspend fun modifyText(tapeText: String, context: Context, uri: Uri): String {
        val title = tapeText.substringBefore(" \uF6E1 ")
        val fileText = readTextFromUri(context, uri)
        val existingChapterNumber = Fb2ChapterTitleFinder.findChapterNumberWithTitle(fileText, title)
        if (existingChapterNumber != null) {
            return "Chapter $existingChapterNumber"
        }

        var previous = 0
        var lastItem = 0
        val sb = StringBuilder(
            tapeText.replace(" \uF6E1 ", "\n</title>\n</p>\n<p>\n1. ")
        )
        for (i in 2..700) {
            val replace = " $i "
            val found = sb.indexOf(replace, startIndex = previous)
            if (found == -1) {
                lastItem = i - 1
                sb.append("\n</p>")
                break
            }
            previous = found
            sb.delete(found, found + replace.length)
            sb.insert(found, "\n</p>\n<p>\n$i. ")
        }

        val fromFile = fileText
            .replace("</section>\n</body>", "</section>\n")
            .replace("\n\n", "\n")
        // Replace ending of the file, to make this Tape the last one

        val result = "$fromFile<section>\n<p>\n<title>$sb\n</section>\n</body>"

        rewriteContent(context = context, uri = uri, text = result)
        val tapeItem = Tape(name = title, verses = lastItem)
        tapesDao.upsert(tapeItem)

        return lastItem.toString()
    }

    @SuppressLint("Recycle")
    private fun rewriteContent(context: Context, uri: Uri, text: String) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream: OutputStream ->
                outputStream.write(text.toByteArray())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun readTextFromUri(context: Context, uri: Uri): String {
        val stringBuilder = StringBuilder()
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    stringBuilder.append(line).append('\n')
                    line = reader.readLine()
                }
            }
        }
        return stringBuilder.toString()
    }
}
