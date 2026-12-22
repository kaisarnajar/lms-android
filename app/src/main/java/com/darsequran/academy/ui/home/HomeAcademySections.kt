package com.darsequran.academy.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.HeroBox
import com.darsequran.academy.ui.common.IconTile
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.SectionHeader
import com.darsequran.academy.ui.common.heroButtonColors
import com.darsequran.academy.ui.common.splitTitle
import com.darsequran.academy.ui.theme.Brand
import com.darsequran.academy.ui.theme.FixedColors

/*
 * The homepage sections that introduce the academy (FeatureCards, HomeAbout, ExperienceBanner and LearnAccordion on
 * the website). Visitors see them; a signed-in student already knows the academy, so Home leaves them out.
 */

private data class Feature(val title: String, val description: String, val icon: ImageVector)

private val features = listOf(
    Feature(
        "Flexible class schedule",
        "Our classes are designed to fit around your work, studies, and family commitments.",
        Icons.Rounded.Schedule,
    ),
    Feature(
        "Qualified teachers",
        "Experienced instructors in Quran recitation, Tajweed, Hifz, Arabic, and Islamic studies.",
        Icons.Rounded.School,
    ),
    Feature(
        "Learn online",
        "Join live classes from home—structured programs for students in India and around the world.",
        Icons.Rounded.Laptop,
    ),
    Feature(
        "Authentic curriculum",
        "Rooted in classical Sunni scholarship—with clear teaching, revision, and steady progress.",
        Icons.AutoMirrored.Rounded.MenuBook,
    ),
    Feature(
        "Fatwa and library",
        "Ask scholars through our Fatwa section and explore the digital library for ongoing study.",
        Icons.AutoMirrored.Rounded.HelpOutline,
    ),
    Feature(
        "Earn certificates",
        "Receive completion certificates upon finishing structured programs.",
        Icons.Rounded.Verified,
    ),
)

/** "Our Excellence": why study here, one row per reason. */
internal fun LazyListScope.excellence() {
    item {
        Spacer(Modifier.height(32.dp))
        SectionHeader("Our Excellence", kicker = "Why choose us")
        AppCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
            features.forEachIndexed { i, feature ->
                if (i > 0) HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Brand.outlineSoft)
                FeatureRow(feature)
            }
        }
    }
}

@Composable
private fun FeatureRow(feature: Feature) {
    Row {
        IconTile(feature.icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(feature.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                feature.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** "About us" on emerald, then the gold "5+ years of experience" band under it. */
internal fun LazyListScope.aboutAcademy(onAbout: () -> Unit) {
    item {
        Spacer(Modifier.height(32.dp))
        HeroBox(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Overline("Who we are", color = Brand.goldLight)
                Spacer(Modifier.height(8.dp))
                Text(
                    splitTitle("About us", Brand.goldLight),
                    style = MaterialTheme.typography.headlineLarge, color = Brand.onHero,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "An online platform for structured Quran and Islamic studies—with qualified teachers, classes " +
                        "generally after Isha salah, and structured progress through each course.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Brand.onHero.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))
                Button(onAbout, colors = heroButtonColors()) { Text("Discover our story") }
            }
        }
        ExperienceBand()
    }
}

@Composable
private fun ExperienceBand() {
    val edge = FixedColors.bandEdge
    Row(
        Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(edge, Brand.goldSoft, edge)))
            .padding(vertical = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.AutoAwesome, null, tint = Brand.onGold)
        Spacer(Modifier.width(12.dp))
        Text("5+ years of experience", style = MaterialTheme.typography.headlineSmall, color = Brand.onGold)
    }
}

private val learningAreas = listOf(
    "Quran Recitation (Nazira)" to
        "Build fluent reading from the Arabic script with correct pronunciation and steady progress.",
    "Tajweed & Memorization" to
        "Apply rules of Tajweed and structured Hifz plans with regular revision and teacher feedback.",
    "Arabic & Islamic Studies" to
        "Understand the language of the Quran and core Islamic knowledge—Aqeedah, Fiqh, and Seerah.",
    "Group Classes" to
        "Join live online group sessions with fellow students—structured lessons, teacher guidance, and a " +
        "supportive learning community.",
)

/** "What you'll learn": one open at a time, the first to begin with. */
internal fun LazyListScope.learningAreas(onCourses: () -> Unit) {
    item {
        var open by rememberSaveable { mutableIntStateOf(0) }
        Spacer(Modifier.height(32.dp))
        SectionHeader("What you'll learn", kicker = "Learning areas")
        AppCard(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            learningAreas.forEachIndexed { i, (title, body) ->
                if (i > 0) HorizontalDivider(color = Brand.outlineSoft)
                ExpandableRow(title, open == i, { open = if (open == i) -1 else i }) {
                    Text(
                        body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onCourses, contentPadding = PaddingValues(0.dp)) { Text("Start learning →") }
                }
            }
        }
    }
}

/** A question or topic that opens to show its text, with the website's round gold plus and minus. */
@Composable
fun ExpandableRow(title: String, open: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { stateDescription = if (open) "Expanded" else "Collapsed" }
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, Brand.gold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                val icon = if (open) Icons.Rounded.Remove else Icons.Rounded.Add
                Icon(icon, null, tint = Brand.gold, modifier = Modifier.size(18.dp))
            }
        }
        AnimatedVisibility(open) { Column(Modifier.padding(bottom = 12.dp)) { content() } }
    }
}
