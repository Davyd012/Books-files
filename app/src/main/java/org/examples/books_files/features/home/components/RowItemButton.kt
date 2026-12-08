package org.examples.books_files.features.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class HomeActionIcon { File, Text }

@Composable
fun RowButtonItem(
    extracted: () -> Unit,
    imageVector: HomeActionIcon,
    title: String,
    description: String,
    subtitleAccessibilityText: String? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .alpha(if (enabled) 1f else 0.55f)
            .clickable(enabled = enabled, role = Role.Button, onClick = extracted)
            .semantics { role = Role.Button }
            .background(colors.primaryContainer)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(32.dp)) {
            val unit = size.width / 24f
            val strokeWidth = 1.7.dp.toPx()
            val color = colors.onPrimaryContainer
            if (imageVector == HomeActionIcon.File) {
                val document = Path().apply {
                    moveTo(6f * unit, 2f * unit)
                    lineTo(15f * unit, 2f * unit)
                    lineTo(21f * unit, 8f * unit)
                    lineTo(21f * unit, 22f * unit)
                    lineTo(6f * unit, 22f * unit)
                    close()
                    moveTo(15f * unit, 2f * unit)
                    lineTo(15f * unit, 8f * unit)
                    lineTo(21f * unit, 8f * unit)
                }
                drawPath(document, color, style = Stroke(width = strokeWidth))
            } else {
                val page = Path().apply {
                    moveTo(6f * unit, 2f * unit)
                    lineTo(15f * unit, 2f * unit)
                    lineTo(21f * unit, 8f * unit)
                    lineTo(21f * unit, 22f * unit)
                    lineTo(6f * unit, 22f * unit)
                    close()
                    moveTo(15f * unit, 2f * unit)
                    lineTo(15f * unit, 8f * unit)
                    lineTo(21f * unit, 8f * unit)
                    moveTo(9f * unit, 12f * unit)
                    lineTo(18f * unit, 12f * unit)
                    moveTo(9f * unit, 16f * unit)
                    lineTo(18f * unit, 16f * unit)
                    moveTo(9f * unit, 20f * unit)
                    lineTo(16f * unit, 20f * unit)
                }
                drawPath(page, color, style = Stroke(width = strokeWidth))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = typography.titleLarge.copy(
                    color = colors.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                description,
                modifier = Modifier.semantics {
                    if (subtitleAccessibilityText != null) contentDescription = subtitleAccessibilityText
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = typography.bodyMedium.copy(color = colors.onPrimaryContainer.copy(alpha = 0.68f))
            )
        }
    }
}
