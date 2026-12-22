package com.darsequran.academy.ui.courses

import com.darsequran.academy.data.remote.Teacher
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darsequran.academy.data.remote.Course
import com.darsequran.academy.data.remote.Enrollment
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.rememberPlainText
import com.darsequran.academy.ui.common.rupees
import com.darsequran.academy.ui.theme.Brand
import com.darsequran.academy.ui.common.courseFeeText

@Composable
fun CourseCard(course: Course, onClick: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        CourseThumbnail(course.category, 112.dp)
        Column(Modifier.padding(16.dp)) {
            CourseTags(course.category, course.level)
            Spacer(Modifier.height(8.dp))
            Text(course.title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                rememberPlainText(course.description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            course.teacher?.let {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(it.name, it.imageUrl, 32.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(it.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            it.specialization,
                            style = MaterialTheme.typography.bodySmall,
                            color = Brand.gold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            CourseFees(course)
        }
    }
}

/** The course fee carries its "/ month", so it gets the wider half. */
private const val FEE_SHARE = 1.4f

@Composable
private fun CourseFees(course: Course) {
    Row(verticalAlignment = Alignment.Bottom) {
        val enrollment = if (course.priceInrPaise > 0) rupees(course.priceInrPaise) else "Free"
        FeeBlock("Enrollment", enrollment, Modifier.weight(1f))
        FeeBlock("Course fee", courseFeeText(course), Modifier.weight(FEE_SHARE))
    }
}

@Composable
private fun FeeBlock(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun AboutCourse(course: Course) {
    AppCard(Modifier.fillMaxWidth()) {
        Text("About this course", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            rememberPlainText(course.description).ifBlank { "Details will be shared by the academy." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun CourseTeacher(teacher: Teacher, onOpen: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Text("Your teacher", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(teacher.name, teacher.imageUrl, 56.dp, ring = true)
            Spacer(Modifier.width(14.dp))
            Column {
                Overline("Instructor")
                Text(teacher.name, style = MaterialTheme.typography.titleMedium)
                Text(teacher.specialization, style = MaterialTheme.typography.bodySmall, color = Brand.gold)
            }
        }
    }
}

/** The website's "Fees and enrollment" card; the button itself stays in the bar at the bottom. */
@Composable
internal fun FeesCard(course: Course) {
    AppCard(Modifier.fillMaxWidth()) {
        Overline("Course enrollment")
        Spacer(Modifier.height(4.dp))
        Text("Fees and enrollment", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(14.dp))
        CourseFees(course)
        Spacer(Modifier.height(12.dp))
        Text(
            FEES_NOTE,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val FEES_NOTE = "Fees are set by the academy for each course. Paid courses require an enrollment fee " +
    "before access is granted; monthly fees are paid from your profile after enrollment is active."
