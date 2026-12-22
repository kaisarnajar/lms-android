package com.darsequran.academy.ui.courses

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.darsequran.academy.data.remote.Course
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.formatCalendarDate
import com.darsequran.academy.ui.common.courseFeeText
import com.darsequran.academy.ui.common.rupees
import com.darsequran.academy.ui.theme.Brand

/** The languages classes are taught in (config/brand.ts teachingLanguages). */
internal const val TEACHING_LANGUAGES = "English, Urdu, Kashmiri"

/** What a parent checks first, in the website's words and order (components/courses/CourseKeyFacts.tsx). */
internal fun courseKeyFacts(course: Course): List<Pair<String, String>> = listOf(
    "Starts" to (course.startDate.ifBlank { null }?.let(::formatCalendarDate) ?: "To be announced"),
    "Duration" to course.duration.ifBlank { "—" },
    "Level" to course.level.ifBlank { "All levels" },
    "Fee" to courseFeeText(course),
    "Enrollment fee" to if (course.priceInrPaise > 0) rupees(course.priceInrPaise) else "Free",
    "Class format" to "Live online classes on Google Meet",
    "Class size" to "Small groups; one-to-one available",
    "Languages" to TEACHING_LANGUAGES,
    "Certificate" to "Yes, on completion",
    "Teacher" to (course.teacher?.name ?: "To be announced"),
)

@Composable
internal fun CourseKeyFacts(course: Course) {
    AppCard(Modifier.fillMaxWidth()) {
        Text("Key facts", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        FactRows(courseKeyFacts(course))
    }
}

/** Label and value lines, one under the other, as the website's fact lists. */
@Composable
internal fun FactRows(facts: List<Pair<String, String>>) {
    facts.forEachIndexed { i, (label, value) ->
        if (i > 0) HorizontalDivider(color = Brand.outlineSoft)
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Text(label, Modifier.weight(LABEL_SHARE), style = MaterialTheme.typography.titleSmall)
            Text(
                value,
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val LABEL_SHARE = 0.72f
