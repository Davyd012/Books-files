package org.examples.books_files.features.home.components

import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.examples.books_files.App

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InputTextDialog(onDismissRequest: () -> Unit, saveText: (String) -> Unit, initialText: String) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var textFieldValue by remember { mutableStateOf(TextFieldValue(initialText)) }
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val backPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    DisposableEffect(Unit) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveText(textFieldValue.text)
                onDismissRequest()
            }
        }
        backPressedDispatcher?.addCallback(callback)

        onDispose {
            callback.remove()
        }
    }

    Surface {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .background(colors.tertiary)
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(top = App.statusBarHeight)
                    .padding(horizontal = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        saveText(textFieldValue.text)
                        onDismissRequest()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                    Text(
                        text = "Input Tape text",
                        style = typography.titleLarge.copy(
                            color = colors.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .imePadding()
            ) {
                val scrollState = rememberScrollState()
                val bringIntoViewRequester = remember { BringIntoViewRequester() }
                val topSpace = 24.dp
                val bottomSpace = 32.dp
                val horizontalPadding = 24.dp
                val minEditorHeight = (maxHeight - topSpace - bottomSpace).coerceAtLeast(0.dp)
                val cursorOffset = textFieldValue.selection.end

                LaunchedEffect(cursorOffset, textLayoutResult) {
                    val layoutResult = textLayoutResult ?: return@LaunchedEffect
                    val safeOffset = cursorOffset.coerceIn(0, textFieldValue.text.length)
                    val cursorRect = layoutResult.getCursorRect(safeOffset)
                    bringIntoViewRequester.bringIntoView(cursorRect)
                    delay(300)
                    bringIntoViewRequester.bringIntoView(cursorRect)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = horizontalPadding)
                ) {
                    Spacer(Modifier.height(topSpace))

                    BasicTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minEditorHeight)
                            .bringIntoViewRequester(bringIntoViewRequester),
                        value = textFieldValue,
                        onValueChange = { textFieldValue = it },
                        textStyle = TextStyle(fontSize = 17.sp, color = colors.onPrimaryContainer),
                        cursorBrush = SolidColor(colors.onPrimaryContainer),
                        enabled = true,
                        onTextLayout = { textLayoutResult = it },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboardController?.hide()
                            saveText(textFieldValue.text)
                        }),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = minEditorHeight)
                            ) {
                                if (textFieldValue.text.isEmpty()) Text(
                                    "Tape text",
                                    style = TextStyle(
                                        color = colors.onPrimaryContainer.copy(alpha = 0.3f),
                                        fontSize = 17.sp
                                    )
                                )
                                innerTextField()
                            }
                        }
                    )

                    Spacer(Modifier.height(bottomSpace))
                }
            }
        }
    }
}
