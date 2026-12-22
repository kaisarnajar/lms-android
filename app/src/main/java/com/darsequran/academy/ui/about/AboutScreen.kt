package com.darsequran.academy.ui.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.ArabicText
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.BackTopBar
import com.darsequran.academy.ui.common.GoldOutlineButton
import com.darsequran.academy.ui.common.HeroBox
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.PrimaryButton
import com.darsequran.academy.ui.common.SectionHeader
import com.darsequran.academy.ui.common.openWeb
import com.darsequran.academy.ui.common.splitTitle
import com.darsequran.academy.ui.courses.FactRows
import com.darsequran.academy.ui.theme.Brand

/** The website's About page: the story, the facts, the mission, the people and the values. */
@Composable
fun AboutScreen(onBack: () -> Unit, onTeachers: () -> Unit, onContact: () -> Unit) {
    Scaffold(topBar = { BackTopBar("About us", onBack) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            OurStory()
            Section("At a glance", "Darse Quran Academy") { AppCard(Modifier.fillMaxWidth()) { FactRows(AT_A_GLANCE) } }
            VisionAndMission()
            Section("Our Initiatives", "What we do") { INITIATIVES.forEach { InitiativeCard(it) } }
            Section("Our Foundation", "Leadership") { Foundation() }
            Section("Our Values", "What we stand for") {
                VALUES.forEach { (title, text) -> TextCard(title, text) }
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton("Meet our teachers", onTeachers)
                GoldOutlineButton("Contact us", onContact)
            }
        }
    }
}

@Composable
private fun Section(title: String, kicker: String, content: @Composable ColumnScope.() -> Unit) {
    Spacer(Modifier.height(32.dp))
    SectionHeader(title, kicker = kicker)
    Column(
        Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun OurStory() {
    HeroBox(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Overline("Who we are", color = Brand.goldLight)
            Spacer(Modifier.height(8.dp))
            Text(
                splitTitle("Our Story", Brand.goldLight),
                style = MaterialTheme.typography.headlineLarge, color = Brand.onHero,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                OUR_STORY,
                style = MaterialTheme.typography.bodyMedium,
                color = Brand.onHero.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun VisionAndMission() {
    Section("Vision & Mission", "Our purpose") {
        Text(VISION, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextCard("Our Core Mission", MISSION)
        AppCard(Modifier.fillMaxWidth()) {
            Text("Key Objectives", style = MaterialTheme.typography.titleLarge)
            Points(OBJECTIVES)
        }
        AppCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                ArabicText(
                    "وَمَنْ أَحْسَنُ قَوْلًا مِّمَّن دَعَا إِلَى " +
                        "اللَّهِ وَعَمِلَ صَالِحًا وَقَالَ إِنَّنِي مِنَ الْمُسْلِمِينَ",
                    color = MaterialTheme.colorScheme.primary, size = 24,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "“And who is better in speech than one who calls to Allah, does righteousness, and says, " +
                        "‘Indeed, I am of the Muslims.’”",
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Overline("Qur'an 41:33")
            }
        }
    }
}

@Composable
private fun TextCard(title: String, text: String) {
    AppCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InitiativeCard(initiative: Initiative) {
    AppCard(Modifier.fillMaxWidth()) {
        Text(initiative.title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            initiative.intro,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Points(initiative.points)
    }
}

/** A list with the website's small gold dots. */
@Composable
private fun Points(points: List<String>) {
    Spacer(Modifier.height(6.dp))
    points.forEach { point ->
        Row(Modifier.padding(vertical = 4.dp)) {
            Box(Modifier.padding(top = 8.dp).size(6.dp).clip(CircleShape).background(Brand.gold))
            Spacer(Modifier.width(10.dp))
            Text(point, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Foundation() {
    LEADERSHIP.forEach { AppCard(Modifier.fillMaxWidth()) { PersonRow(it) } }
    AppCard(Modifier.fillMaxWidth()) {
        Text("Guidance & Supervision", style = MaterialTheme.typography.titleLarge)
        SUPERVISORS.forEach {
            Spacer(Modifier.height(14.dp))
            PersonRow(it)
        }
    }
    AppCard(Modifier.fillMaxWidth()) {
        Text("Executive Committee", style = MaterialTheme.typography.titleLarge)
        Points(COMMITTEE)
    }
}

@Composable
private fun PersonRow(person: Person) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(person.name, person.image, 60.dp, ring = true)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(person.name, style = MaterialTheme.typography.titleMedium)
            Text(person.role, style = MaterialTheme.typography.bodySmall, color = Brand.gold)
            person.link?.let { link ->
                TextButton({ openWeb(context, link) }, contentPadding = PaddingValues(0.dp)) { Text("LinkedIn") }
            }
        }
    }
}
