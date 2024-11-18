package org.examples.books_files.features.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
        viewModelScope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(tapeText = value)
            }
        }
    }

    fun modifyText(uri: Uri, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val lastItem = textUtils.modifyText(state.value.tapeText, context, uri)
            _state.update {
                it.copy(countVerses = lastItem)
            }
        }
    }
}