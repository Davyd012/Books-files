package org.examples.books_files.features.home

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.examples.books_files.commons.core.database.tape.Tape

sealed interface ConversionOutcome {
    data class Saved(val verses: Int) : ConversionOutcome
    data class AlreadyPresent(val chapter: Int) : ConversionOutcome
    data class Failed(val message: String) : ConversionOutcome
    data class SavedHistoryFailed(val verses: Int) : ConversionOutcome
}

data class HomeState(
    val tapeText: String = "",
    val detectedVerseCount: Int? = null,
    val selectedFileUri: Uri? = null,
    val selectedFileName: String? = null,
    val isProcessing: Boolean = false,
    val outcome: ConversionOutcome? = null,
    val tapes: Flow<List<Tape>> = emptyFlow(),
)
