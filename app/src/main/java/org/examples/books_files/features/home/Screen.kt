package org.examples.books_files.features.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.examples.books_files.R
import org.examples.books_files.features.home.components.InputTextDialog
import org.examples.books_files.features.home.components.HomeActionIcon
import org.examples.books_files.features.home.components.RowButtonItem
import org.examples.books_files.features.home.components.StartButton
import org.examples.books_files.navigation.Navigator

@Composable
fun HomeScreen(vm: HomeViewModel, nav: Navigator) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    var openInputScreen by remember { mutableStateOf(false) }
    var isOpeningReader by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val isBusy = state.isProcessing || isOpeningReader

    if (openInputScreen) {
        InputTextDialog(
            onDismissRequest = { openInputScreen = false },
            saveText = { it: String -> vm.setText(it) },
            initialText = state.tapeText,
        )
        return
    }

    val pickPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { result ->
        result?.let {
            vm.setSelectedFile(it, context)
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Scaffold { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .paint(
                        painterResource(id = R.drawable.background),
                        contentScale = ContentScale.Crop
                    )
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(bottom = 72.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    RowButtonItem(
                        { pickPictureLauncher.launch(arrayOf("*/*")) },
                        HomeActionIcon.File,
                        "Choose file",
                        state.selectedFileName ?: if (state.selectedFileUri == null) {
                            "Select the FB2 file to update"
                        } else "FB2 file selected",
                        subtitleAccessibilityText = state.selectedFileName,
                        enabled = !isBusy,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    RowButtonItem(
                        { openInputScreen = true },
                        HomeActionIcon.Text,
                        "Input text",
                        state.detectedVerseCount?.let { count ->
                            "$count ${if (count == 1) "verse" else "verses"} detected"
                        } ?: if (state.tapeText.isBlank()) {
                            "Paste the tape text to convert"
                        } else "Verse count unavailable",
                        enabled = !isBusy,
                    )
                    state.selectedFileUri?.let { uri ->
                        Spacer(modifier = Modifier.height(12.dp))
                        RowButtonItem(
                            extracted = {
                                if (!isOpeningReader) {
                                    isOpeningReader = true
                                    scope.launch {
                                        try { openInMoonReaderPro(context, uri, state.tapeText) }
                                        finally { isOpeningReader = false }
                                    }
                                }
                            },
                            imageVector = HomeActionIcon.Text,
                            title = stringResource(R.string.open_in_moon_reader_pro),
                            description = stringResource(R.string.moon_reader_pro_description),
                            enabled = !isBusy,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(androidx.compose.ui.Alignment.BottomCenter),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    state.outcome?.let { outcome ->
                        val message = when (outcome) {
                            is ConversionOutcome.Saved -> "${outcome.verses} ${if (outcome.verses == 1) "verse" else "verses"} added"
                            is ConversionOutcome.AlreadyPresent -> "Already in chapter ${outcome.chapter}"
                            is ConversionOutcome.Failed -> outcome.message
                            is ConversionOutcome.SavedHistoryFailed -> "File updated with ${outcome.verses} ${if (outcome.verses == 1) "verse" else "verses"}; history wasn't saved"
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            tonalElevation = 2.dp,
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StartButton(
                            text = if (state.isProcessing) "Updating…" else "Start",
                            enabled = state.selectedFileUri != null && state.tapeText.isNotBlank() && !isBusy,
                            primary = true,
                        ) {
                            vm.modifyText(context)
                        }
                        StartButton("Added Tapes") {
                            nav.toTapes()
                        }
                    }
                }
            }
        }
    }
}
