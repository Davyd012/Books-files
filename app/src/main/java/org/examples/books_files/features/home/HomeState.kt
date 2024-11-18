package org.examples.books_files.features.home

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.examples.books_files.commons.core.database.tape.Tape

data class HomeState (
    val tapeText: String = "",
    val countVerses: Int = 0,
    val tapes: Flow<List<Tape>> = emptyFlow(),
)