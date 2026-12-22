package com.darsequran.academy.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darsequran.academy.data.remote.BlogPost
import com.darsequran.academy.data.remote.Fatwa
import com.darsequran.academy.data.remote.LibraryItem
import com.darsequran.academy.data.remote.SiteAnnouncement
import com.darsequran.academy.data.remote.Teacher
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.RemoteImage
import com.darsequran.academy.ui.common.formatDate
import com.darsequran.academy.ui.common.rememberPlainText
import com.darsequran.academy.ui.theme.Brand

/* The website's cards for articles, fatwas, books to read, announcements and teachers, on Home and in Explore. */

private const val COVER_RATIO = 16f / 10
private const val WIDE_RATIO = 16f / 9
private const val ANONYMOUS = "Anonymous"

/** A topic or category in a soft pill (the website's rounded accent-muted tag). */
@Composable
internal fun TopicPill(text: String, modifier: Modifier = Modifier) {
    if (text.isBlank()) return
    Text(
        text,
        modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

/** A quieter square tag, for a book's level and language. */
@Composable
private fun FactTag(text: String) {
    Text(
        text,
        Modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** "Read more →": the card itself is the link, this says so. */
@Composable
private fun CardLink(text: String) {
    Spacer(Modifier.height(12.dp))
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun Muted(text: String, style: TextStyle = MaterialTheme.typography.bodySmall, lines: Int = 1) {
    if (text.isBlank()) return
    Text(
        text, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = lines, overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun CardTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
fun BlogRow(post: BlogPost, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AppCard(modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        post.images.firstOrNull()?.let {
            RemoteImage(it.imagePath, null, Modifier.fillMaxWidth().aspectRatio(COVER_RATIO))
        }
        Column(Modifier.padding(16.dp)) {
            Muted(formatDate(post.createdAt))
            Spacer(Modifier.height(6.dp))
            CardTitle(post.title)
            post.createdBy?.name?.let {
                Spacer(Modifier.height(2.dp))
                Muted("By $it")
            }
            Spacer(Modifier.height(8.dp))
            Muted(rememberPlainText(post.excerpt ?: post.body), MaterialTheme.typography.bodyMedium, lines = 3)
            CardLink("Read more →")
        }
    }
}

@Composable
fun FatwaRow(fatwa: Fatwa, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AppCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TopicPill(fatwa.category, Modifier.weight(1f, fill = false))
            Spacer(Modifier.width(8.dp))
            fatwa.answeredAt?.let { Muted(formatDate(it)) }
        }
        Spacer(Modifier.height(8.dp))
        CardTitle(fatwa.title)
        Spacer(Modifier.height(6.dp))
        Muted(rememberPlainText(fatwa.question), MaterialTheme.typography.bodyMedium, lines = 3)
        askedBy(fatwa)?.let {
            Spacer(Modifier.height(10.dp))
            Muted(it)
        }
        CardLink("Read answer →")
    }
}

/** "Asked by …", unless the question was sent without a name. */
internal fun askedBy(fatwa: Fatwa): String? =
    fatwa.askerName?.takeIf { it.isNotBlank() && it != ANONYMOUS }?.let { "Asked by $it" }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryCard(item: LibraryItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AppCard(modifier, onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        if (item.imagePath != null) {
            RemoteImage(item.imagePath, item.title, Modifier.fillMaxWidth().aspectRatio(WIDE_RATIO))
        }
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TopicPill(item.topic)
                Spacer(Modifier.weight(1f))
                if (item.pdfUrl != null) {
                    Icon(Icons.Rounded.PictureAsPdf, "PDF available", Modifier.size(20.dp), tint = Brand.gold)
                }
            }
            Spacer(Modifier.height(10.dp))
            CardTitle(item.title)
            if (item.author.isNotBlank()) Muted("by ${item.author}", MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) { listOf(item.level, item.language).filter { it.isNotBlank() }.forEach { FactTag(it) } }
        }
    }
}

@Composable
fun AnnouncementCard(item: SiteAnnouncement, modifier: Modifier = Modifier, onClick: () -> Unit) {
    AppCard(modifier, onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        item.images.firstOrNull()?.let {
            RemoteImage(it.imagePath, null, Modifier.fillMaxWidth().aspectRatio(WIDE_RATIO))
        }
        Column(Modifier.padding(16.dp)) {
            val event = listOfNotNull(item.eventDate?.let { formatDate(it) }, item.location?.ifBlank { null })
            event.forEach { Overline(it) }
            if (event.isNotEmpty()) Spacer(Modifier.height(6.dp))
            CardTitle(item.title)
            Spacer(Modifier.height(8.dp))
            Muted(rememberPlainText(item.body), MaterialTheme.typography.bodyMedium, lines = 3)
            Spacer(Modifier.height(12.dp))
            Muted("Posted ${formatDate(item.createdAt)}")
            CardLink("Read more →")
        }
    }
}

@Composable
internal fun TeacherCard(teacher: Teacher, onClick: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row {
            Avatar(teacher.name, teacher.imageUrl, 76.dp, ring = true)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                CardTitle(teacher.name)
                Text(teacher.specialization, style = MaterialTheme.typography.titleSmall, color = Brand.gold)
                Spacer(Modifier.height(6.dp))
                Muted(teacher.bio, MaterialTheme.typography.bodyMedium, lines = 3)
                Spacer(Modifier.height(10.dp))
                Overline("View profile →")
            }
        }
    }
}
