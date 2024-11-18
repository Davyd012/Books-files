package org.examples.books_files.features.tapes_list

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.examples.books_files.commons.core.database.tape.Tape

data class TapesListState (
    val tapes: Flow<List<Tape>> = emptyFlow(),
)