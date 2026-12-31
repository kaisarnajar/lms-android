package com.darsequran.academy.ui.manage.analytics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darsequran.academy.ui.common.formatCount
import com.darsequran.academy.ui.manage.common.Divider

@Composable
internal fun PathText(path: String) = Text(
    path,
    style = MaterialTheme.typography.bodySmall,
    fontFamily = FontFamily.Monospace,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
)

@Composable
internal fun <T> Table(headers: List<String>, rows: List<T>, empty: String, row: @Composable (T) -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    if (rows.isEmpty()) {
        Text(empty, style = MaterialTheme.typography.bodyMedium, color = muted)
        return
    }
    Column {
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.Bottom) {
            val style = MaterialTheme.typography.labelSmall.copy(color = muted)
            Text(headers.first(), Modifier.weight(1f), style = style)
            headers.drop(1).forEach { NumberCell(it, style) }
        }
        rows.forEach {
            Divider()
            row(it)
        }
    }
}

@Composable
internal fun TableRow(numbers: List<Int>, modifier: Modifier = Modifier, first: @Composable () -> Unit) {
    Row(modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { first() }
        numbers.forEach { NumberCell(formatCount(it), MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun NumberCell(text: String, style: TextStyle) =
    Text(text, Modifier.width(76.dp).padding(start = 8.dp), style = style, textAlign = TextAlign.End)
