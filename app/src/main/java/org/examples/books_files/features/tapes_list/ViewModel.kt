package org.examples.books_files.features.tapes_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.examples.books_files.commons.core.database.tape.TapeDao


class TapesListViewModel(private val tapesDao: TapeDao) : ViewModel() {
    private val _state = MutableStateFlow(TapesListState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val tapes = tapesDao.getAllTapes()
            _state.update {
                it.copy(
                    tapes = tapes
                )
            }
        }
    }
}