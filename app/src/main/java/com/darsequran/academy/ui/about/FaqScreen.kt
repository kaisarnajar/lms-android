package com.darsequran.academy.ui.about

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.darsequran.academy.ui.common.AppCard
import com.darsequran.academy.ui.common.BackTopBar
import com.darsequran.academy.ui.common.GoldOutlineButton
import com.darsequran.academy.ui.common.SectionHeader
import com.darsequran.academy.ui.home.ExpandableRow
import com.darsequran.academy.ui.theme.Brand

/** The website's /faq: how classes, fees and enrollment work. One answer is open at a time. */
@Composable
fun FaqScreen(onBack: () -> Unit, onContact: () -> Unit) {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(topBar = { BackTopBar("Questions & answers", onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                Text(
                    "How our online classes, fees and enrollment work.",
                    Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(FAQ_GROUPS, key = { it.heading }) { group ->
                Spacer(Modifier.height(24.dp))
                SectionHeader(group.heading)
                FaqCard(group, open) { open = if (open == it) null else it }
            }
            item {
                Spacer(Modifier.height(24.dp))
                GoldOutlineButton("Contact us", onContact, Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

@Composable
private fun FaqCard(group: FaqGroup, open: String?, onToggle: (String) -> Unit) {
    AppCard(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        group.items.forEachIndexed { i, faq ->
            if (i > 0) HorizontalDivider(color = Brand.outlineSoft)
            ExpandableRow(faq.question, open == faq.question, { onToggle(faq.question) }) {
                Text(
                    faq.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
