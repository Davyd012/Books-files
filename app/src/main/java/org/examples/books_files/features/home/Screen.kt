package org.examples.books_files.features.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import org.examples.books_files.R
import org.examples.books_files.features.home.components.InputTextDialog
import org.examples.books_files.features.home.components.ListOfPreviousTapes
import org.examples.books_files.features.home.components.RowButtonItem
import org.examples.books_files.features.home.components.StartButton
import org.examples.books_files.navigation.Navigator

@Composable
fun HomeScreen(vm: HomeViewModel, nav: Navigator) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    var uri: Uri? by remember { mutableStateOf(null) }
    var openInputScreen by remember { mutableStateOf(false) }
    var openListOfTapesScreen by remember { mutableStateOf(false) }

    when {
        openInputScreen -> {
            InputTextDialog(
                onDismissRequest = { openInputScreen = false },
                saveText = { it: String -> vm.setText(it) },
                initialText = state.tapeText,
            )
            return
        }

        openListOfTapesScreen -> ListOfPreviousTapes(
            onDismissRequest = { openListOfTapesScreen = false },
            tapes = state.tapes
        )
    }

    val pickPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { result ->
        result?.let {
            uri = it
        }
    }

    Surface {
        Box(
            modifier = Modifier.paint(
                painterResource(id = R.drawable.background),
                contentScale = ContentScale.Crop
            )
        ) {
            Column {
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(120.dp))
                RowButtonItem(
                    { pickPictureLauncher.launch(arrayOf("*/*")) },
                    Icons.Default.Create,
                    "Choose file",
                    "The file, from which app will get text for the Tape"
                )
                Spacer(modifier = Modifier.height(10.dp))
                RowButtonItem(
                    { openInputScreen = true },
                    Icons.Default.MailOutline,
                    "Input text",
                    "The text, the app will convert"
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .padding(horizontal = 25.dp, vertical = 20.dp)
                ) {
                    StartButton("Start") {
                        uri?.let {
                            vm.modifyText(it, context)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    StartButton(state.countVerses.toString()) {
                        nav.toTapes()
                    }
                }
            }
        }
    }
}