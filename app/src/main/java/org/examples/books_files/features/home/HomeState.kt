package org.examples.books_files.features.home

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.examples.books_files.commons.core.database.tape.Tape

data class HomeState (
    val tapeText: String = "",
    val resultText: String = "0",
    val selectedFileUri: Uri? = null,
    val isProcessing: Boolean = false,
    val tapes: Flow<List<Tape>> = emptyFlow(),
)
