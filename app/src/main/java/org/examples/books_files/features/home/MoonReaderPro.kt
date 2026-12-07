package org.examples.books_files.features.home

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.examples.books_files.R
import org.examples.books_files.commons.core.Fb2ChapterEditor
import org.examples.books_files.commons.core.Fb2ChapterSearchPhrase
import org.xml.sax.SAXException
import java.io.IOException

private const val MOON_READER_PRO = "com.flyersoft.moonreaderp"

internal suspend fun openInMoonReaderPro(context: Context, uri: Uri, tapeText: String) {
    val intent = listOf("application/octet-stream", "application/x-fictionbook+xml")
        .asSequence()
        .map { mime ->
            Intent(Intent.ACTION_VIEW).apply {
                setPackage(MOON_READER_PRO)
                setDataAndType(uri, mime)
                clipData = ClipData.newRawUri("Selected FB2", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        .firstOrNull { it.resolveActivity(context.packageManager) != null }

    if (intent == null) {
        Toast.makeText(context, R.string.moon_reader_pro_unavailable, Toast.LENGTH_LONG).show()
        return
    }

    val title = Fb2ChapterEditor.tapeTitle(tapeText)
    val phrase = if (title.isBlank()) null else withContext(Dispatchers.IO) {
        // Failure to extract a phrase should not prevent handing off the book.
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                Fb2ChapterSearchPhrase.find(stream.readBytes().decodeToString(throwOnInvalidSequence = true), title)
            }
        } catch (_: IOException) {
            null
        } catch (_: SAXException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val copied = if (phrase != null && clipboard != null) {
        clipboard.setPrimaryClip(
            ClipData.newPlainText(context.getString(R.string.moon_reader_search_phrase), phrase)
        )
        true
    } else false

    try {
        context.startActivity(intent)
        if (copied) {
            Toast.makeText(context, R.string.moon_reader_search_copied, Toast.LENGTH_LONG).show()
        } else if (title.isNotBlank()) {
            Toast.makeText(context, R.string.moon_reader_search_not_found, Toast.LENGTH_LONG).show()
        }
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.moon_reader_pro_unavailable, Toast.LENGTH_LONG).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, R.string.moon_reader_open_failed, Toast.LENGTH_LONG).show()
    }
}
