package com.darsequran.academy.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darsequran.academy.data.remote.Review
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.SectionHeader
import com.darsequran.academy.ui.theme.Brand

private const val MAX_STARS = 5

/** Longer reviews are cut here, with "Read more", so the cards in the row share one height (the website's clamp). */
private const val QUOTE_LINES = 5

/** The website's StudentTestimonials: approved reviews, or an invitation to write the first. */
internal fun LazyListScope.testimonials(reviews: List<Review>, onWriteReview: () -> Unit) {
    item {
        Spacer(Modifier.height(32.dp))
        SectionHeader(
            "What our students say",
            kicker = "Student stories",
            description = "Hear from learners across Jammu & Kashmir and beyond who study with us online.",
            action = "Write",
            onAction = onWriteReview,
        )
    }
    if (reviews.isEmpty()) {
        item {
            Text(
                "Be the first to share your experience — your review may appear here after admin approval.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            )
        }
        return
    }
    item {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(reviews, key = { "r" + it.id }) { TestimonialCard(it) }
        }
    }
}

@Composable
internal fun TestimonialCard(review: Review) {
    var reading by rememberSaveable { mutableStateOf(false) }
    var cut by remember { mutableStateOf(false) }
    AppCard(Modifier.width(290.dp)) {
        Stars(review.rating)
        Spacer(Modifier.height(10.dp))
        Text(
            "“${review.quote}”",
            style = MaterialTheme.typography.bodyMedium,
            minLines = QUOTE_LINES,
            maxLines = QUOTE_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { cut = it.hasVisualOverflow },
        )
        // The row keeps its height whether or not there is more to read, so the cards line up.
        Row(Modifier.height(40.dp)) {
            if (cut) TextButton({ reading = true }, contentPadding = PaddingValues(0.dp)) { Text("Read more") }
        }
        HorizontalDivider(color = Brand.outlineSoft)
        Spacer(Modifier.height(12.dp))
        Reviewer(review)
    }
    if (reading) AlertDialog(
        onDismissRequest = { reading = false },
        title = { Reviewer(review) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Stars(review.rating)
                Spacer(Modifier.height(12.dp))
                Text("“${review.quote}”", style = MaterialTheme.typography.bodyLarge)
            }
        },
        confirmButton = { TextButton({ reading = false }) { Text("Close") } },
    )
}

@Composable
private fun Stars(rating: Int) {
    Row(Modifier.semantics { contentDescription = "$rating out of $MAX_STARS stars" }) {
        repeat(MAX_STARS) { i ->
            Icon(
                if (i < rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                null,
                tint = if (i < rating) Brand.gold else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun Reviewer(review: Review) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(review.name, null)
        Spacer(Modifier.width(12.dp))
        Column {
            val oneLine = TextOverflow.Ellipsis
            review.name?.let { Text(it, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = oneLine) }
            review.location?.let {
                val muted = MaterialTheme.colorScheme.onSurfaceVariant
                Text(it, style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1, overflow = oneLine)
            }
            review.course?.let {
                val label = MaterialTheme.typography.labelMedium
                Text(it, style = label, color = Brand.gold, maxLines = 1, overflow = oneLine)
            }
        }
    }
}
