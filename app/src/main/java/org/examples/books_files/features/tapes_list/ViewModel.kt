package org.examples.books_files.features.tapes_list

import androidx.lifecycle.ViewModel
import org.examples.books_files.commons.core.database.tape.TapeDao


class TapesListViewModel(tapesDao: TapeDao) : ViewModel() {
    val state = TapesListState(tapes = tapesDao.getAllTapes())
}
