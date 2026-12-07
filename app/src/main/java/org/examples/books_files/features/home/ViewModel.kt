package org.examples.books_files.features.home

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.examples.books_files.commons.core.TextModificationResult
import org.examples.books_files.commons.core.TextUtils
import org.examples.books_files.commons.core.database.tape.TapeDao

class HomeViewModel(tapesDao: TapeDao) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    private val textUtils = TextUtils(tapesDao)

    fun setText(value: String) {
        val analysis = textUtils.analyzeTape(value)
        _state.update {
            it.copy(
                tapeText = value,
                detectedVerseCount = analysis?.verses,
                outcome = null,
            )
        }
    }

    fun setSelectedFile(uri: Uri, context: Context) {
        _state.update {
            it.copy(selectedFileUri = uri, selectedFileName = null, outcome = null)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val displayName = try {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null,
                )?.use { cursor ->
                    val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (column >= 0 && cursor.moveToFirst()) cursor.getString(column) else null
                }
            } catch (_: Exception) {
                null
            }
            _state.update { current ->
                if (current.selectedFileUri == uri) {
                    current.copy(selectedFileName = displayName?.takeIf(String::isNotBlank))
                } else current
            }
        }
    }

    fun modifyText(context: Context) {
        val current = _state.value
        val uri = current.selectedFileUri ?: return
        val tapeText = current.tapeText
        if (current.isProcessing || tapeText.isBlank()) return
        _state.update { it.copy(isProcessing = true, outcome = null) }

        viewModelScope.launch(Dispatchers.IO) {
            val outcome = try {
                when (val result = textUtils.modifyText(tapeText, context, uri)) {
                    is TextModificationResult.Saved -> ConversionOutcome.Saved(result.verses)
                    is TextModificationResult.AlreadyPresent -> ConversionOutcome.AlreadyPresent(result.chapter)
                    is TextModificationResult.HistoryFailed -> ConversionOutcome.SavedHistoryFailed(result.verses)
                }
            } catch (_: IllegalArgumentException) {
                ConversionOutcome.Failed("Tape format not recognized. Check the title separator and numbered verses.")
            } catch (_: Exception) {
                ConversionOutcome.Failed("Couldn't update the FB2 file. Check the file and tape text, then try again.")
            }

            _state.update { latest ->
                latest.copy(
                    isProcessing = false,
                    outcome = if (latest.selectedFileUri == uri && latest.tapeText == tapeText) outcome else latest.outcome,
                )
            }
        }
    }
}
