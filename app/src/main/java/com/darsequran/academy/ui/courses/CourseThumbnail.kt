package com.darsequran.academy.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.StatusChip
import com.darsequran.academy.ui.common.Tone
import com.darsequran.academy.ui.theme.Brand
import com.darsequran.academy.ui.theme.FixedColors

private const val GLOW = 0.45f
private const val EDGE = 0.85f
private const val DISC = 0.45f
private const val ICON_SHARE = 0.62f

/** The dark picture over a course card: the category's icon in a ring, lit from behind. */
@Composable
fun CourseThumbnail(category: String, height: Dp, modifier: Modifier = Modifier) {
    val kind = CourseKind.of(category)
    val ring = height * ICON_SHARE
    Box(
        modifier.fillMaxWidth().height(height).background(FixedColors.thumbnail).drawBehind {
            val glow = Brush.radialGradient(
                0f to kind.glow.copy(alpha = GLOW), EDGE to Color.Transparent,
                radius = size.width / 2,
            )
            drawRect(glow)
        },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(ring).clip(CircleShape).background(Color.Black.copy(alpha = DISC))
                .border(2.dp, kind.glow.copy(alpha = GLOW), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // The icons are black line art; the website turns them white.
            Icon(painterResource(kind.icon), null, Modifier.size(ring * ICON_SHARE), tint = Color.White)
        }
    }
}

/** The website's level colours (services/course-display.ts). */
internal fun levelTone(level: String): Tone = when (level) {
    "Beginner" -> Tone.Warning
    "Intermediate" -> Tone.Neutral
    "Advanced" -> Tone.Success
    else -> Tone.Neutral
}

/** The gold category and the level under a course's picture. */
@Composable
internal fun CourseTags(category: String, level: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Overline(category.ifBlank { "Course" }, Brand.gold, Modifier.weight(1f))
        if (level.isNotBlank()) {
            Spacer(Modifier.width(8.dp))
            StatusChip(level, levelTone(level))
        }
    }
}
