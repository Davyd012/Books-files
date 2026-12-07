package org.examples.books_files.features.home.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun StartButton(
    text: String,
    enabled: Boolean = true,
    primary: Boolean = false,
    function: () -> Unit = { },
) {
    val typography = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = function,
        enabled = enabled,
        modifier = Modifier
            .widthIn(min = 112.dp)
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) colors.primary else colors.secondary,
            contentColor = if (primary) colors.onPrimary else colors.onPrimaryContainer,
            disabledContainerColor = (if (primary) colors.primary else colors.secondary).copy(alpha = 0.45f),
            disabledContentColor = colors.onPrimaryContainer.copy(alpha = 0.55f)
        ),
        contentPadding = ButtonDefaults.ContentPadding
    ) {
        Text(
            text,
            style = typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )
    }
}
