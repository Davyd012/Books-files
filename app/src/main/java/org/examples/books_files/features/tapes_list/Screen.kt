package org.examples.books_files.features.tapes_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.examples.books_files.App
import org.examples.books_files.R

@Composable
fun TapesListScreen(vm: TapesListViewModel) {
    val state by vm.state.collectAsState()
    val tapesList by state.tapes.collectAsState(initial = emptyList())

    val typography = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            Text(
                "Added Tapes",
                style = typography.headlineSmall.copy(
                    color = colors.onPrimaryContainer,
                    fontWeight = FontWeight(1000)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primary)
                    .padding(10.dp)
                    .padding(top = App.statusBarHeight)
            )
        }
    ) {
        val padding = it.calculateTopPadding()
        Box(
            modifier = Modifier
                .paint(
                    painterResource(id = R.drawable.background),
                    contentScale = ContentScale.Crop
                )
                .padding(top = padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {

                tapesList.forEachIndexed { i, tape ->
                    val background = if (i % 2 == 0) colors.primary else colors.secondary
                    Row(
                        modifier = Modifier
                            .background(background.copy(alpha = 0.5f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            tape.name,
                            modifier = Modifier.weight(1f),
                            style = typography.titleMedium.copy(color = colors.onPrimaryContainer)
                        )
                        Text(
                            tape.verses.toString(),
                            style = typography.titleMedium.copy(
                                color = colors.onPrimaryContainer,
                                fontWeight = FontWeight(1000)
                            )
                        )
                    }
                }
            }
        }
    }
}