package com.darsequran.academy.ui.about

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.Avatar
import com.darsequran.academy.ui.common.Overline
import com.darsequran.academy.ui.common.openOutside
import com.darsequran.academy.ui.theme.Brand

@Composable
internal fun Foundation() {
    LEADERSHIP.forEach { LeaderCard(it) }
    AppCard(Modifier.fillMaxWidth()) {
        Text("Guidance & Supervision", style = MaterialTheme.typography.titleLarge)
        People(SUPERVISORS)
    }
    AppCard(Modifier.fillMaxWidth()) {
        Text("Executive Committee", style = MaterialTheme.typography.titleLarge)
        People(COMMITTEE)
        Spacer(Modifier.height(14.dp))
        Text(
            "And many other well-wishers.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LeaderCard(leader: Leader) {
    val context = LocalContext.current
    AppCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(leader.name, leader.image, 88.dp, ring = true)
            Spacer(Modifier.height(14.dp))
            Overline(
                leader.role,
                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(leader.name, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                leader.current,
                style = MaterialTheme.typography.bodyMedium, color = Brand.gold, textAlign = TextAlign.Center,
            )
            if (leader.links.isNotEmpty()) Row {
                leader.links.forEach { (label, url) -> TextButton({ openOutside(context, url) }) { Text(label) } }
            }
        }
    }
}

@Composable
private fun People(people: List<Person>) {
    people.forEach {
        Spacer(Modifier.height(14.dp))
        PersonRow(it)
    }
}

@Composable
private fun PersonRow(person: Person) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (person.image == null) InitialsCircle(person.initials)
        else Avatar(person.name, person.image, PHOTO, ring = true)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(person.name, style = MaterialTheme.typography.titleMedium)
            person.role?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Brand.gold) }
        }
    }
}

private val PHOTO = 60.dp

@Composable
private fun InitialsCircle(initials: String) {
    Box(
        Modifier.border(2.dp, Brand.gold.copy(alpha = 0.4f), CircleShape).padding(4.dp).size(PHOTO).clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) { Text(initials, style = MaterialTheme.typography.titleLarge, color = Brand.gold) }
}
