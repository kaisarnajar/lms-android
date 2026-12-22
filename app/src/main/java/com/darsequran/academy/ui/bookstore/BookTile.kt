package com.darsequran.academy.ui.bookstore

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darsequran.academy.data.remote.Book
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.PriceLine
import com.darsequran.academy.ui.common.RemoteImage
import com.darsequran.academy.ui.common.StatusChip
import com.darsequran.academy.ui.common.Tone

private const val COVER_RATIO = 4f / 5

internal fun bookStatusTone(status: String): Tone = when (status) {
    "AVAILABLE" -> Tone.Success
    "COMING_SOON" -> Tone.Info
    else -> Tone.Danger
}

/** The website's BookCard: the cover with the book's status on it, then title, author and price. */
@Composable
fun BookTile(book: Book, modifier: Modifier = Modifier.width(170.dp), onClick: () -> Unit) {
    AppCard(modifier, onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Box {
            RemoteImage(book.imagePath, book.title, Modifier.fillMaxWidth().aspectRatio(COVER_RATIO))
            StatusChip(
                bookStatusLabel(book.status), bookStatusTone(book.status),
                Modifier.align(Alignment.TopEnd).padding(8.dp),
            )
        }
        Column(Modifier.padding(12.dp)) {
            Text(
                book.title, style = MaterialTheme.typography.titleMedium,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Text(
                book.author, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            PriceLine(book.priceInrPaise, book.mrpInrPaise)
        }
    }
}
