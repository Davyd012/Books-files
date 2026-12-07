package org.examples.books_files.features.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.examples.books_files.commons.core.TextUtils
import org.examples.books_files.commons.core.database.tape.TapeDao


class HomeViewModel(tapesDao: TapeDao) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    private val textUtils = TextUtils(tapesDao)

    fun setText(value: String) {
        _state.update {
            it.copy(tapeText = value)
        }
    }

    fun setSelectedFile(uri: Uri) {
        _state.update {
            it.copy(selectedFileUri = uri)
        }
    }

    fun modifyText(context: Context) {
        val uri = state.value.selectedFileUri ?: return
        if (state.value.isProcessing) return

        viewModelScope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(isProcessing = true)
            }
            try {
                val resultText = textUtils.modifyText(state.value.tapeText, context, uri)
                _state.update {
                    it.copy(resultText = resultText)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.update { it.copy(resultText = "Could not update file") }
            } finally {
                _state.update {
                    it.copy(isProcessing = false)
                }
            }
        }
    }
}
