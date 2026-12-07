package org.examples.books_files.features.tapes_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.examples.books_files.App
import org.examples.books_files.R
import org.examples.books_files.commons.core.database.tape.Tape

@Composable
fun TapesListScreen(vm: TapesListViewModel) {
    val tapesList by vm.state.tapes.collectAsState(initial = emptyList())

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
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .padding(top = App.statusBarHeight)
            )
        }
    ) {
        val padding = it.calculateTopPadding()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .paint(
                    painterResource(id = R.drawable.background),
                    contentScale = ContentScale.Crop
                )
                .padding(top = padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            if (tapesList.isEmpty()) {
                Text(
                    "No tapes added yet",
                    modifier = Modifier.align(Alignment.Center),
                    style = typography.titleMedium.copy(color = colors.onPrimaryContainer),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(tapesList) { index, tape ->
                        TapeRow(index = index, tape = tape)
                    }
                }
            }
        }
    }
}

@Composable
private fun TapeRow(index: Int, tape: Tape) {
    val typography = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    val background = if (index % 2 == 0) colors.primary else colors.secondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background.copy(alpha = 0.56f))
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
