package com.darsequran.academy.ui.manage.analytics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.darsequran.academy.data.apiCall
import com.darsequran.academy.data.staff.analytics.AnalyticsApi
import com.darsequran.academy.data.staff.analytics.AnalyticsAudience
import com.darsequran.academy.data.staff.analytics.AnalyticsPage
import com.darsequran.academy.data.staff.analytics.AnalyticsReport
import com.darsequran.academy.data.staff.analytics.AnalyticsSummary
import com.darsequran.academy.data.staff.analytics.AnalyticsVisitor
import com.darsequran.academy.data.staff.analytics.VisitorPage
import com.darsequran.academy.ui.common.Load
import com.darsequran.academy.ui.common.LoadContent
import com.darsequran.academy.ui.common.MessageState
import com.darsequran.academy.ui.common.formatCount
import com.darsequran.academy.ui.common.vmFactory
import com.darsequran.academy.ui.manage.common.DetailCard
import com.darsequran.academy.ui.manage.common.FilterChips
import com.darsequran.academy.ui.manage.common.FilterOption
import com.darsequran.academy.ui.manage.common.ManageScaffold
import com.darsequran.academy.ui.manage.money.Figure
import com.darsequran.academy.ui.manage.money.FigureGrid

@Composable
fun SiteAnalyticsScreen(onBack: () -> Unit) {
    val vm: SiteAnalyticsViewModel = viewModel(
        factory = vmFactory { c ->
            SiteAnalyticsViewModel { range, visitor -> apiCall { c.service<AnalyticsApi>().analytics(range, visitor) } }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val list = rememberLazyListState()
    // Saved, so turning the phone doesn't scroll back to a visitor opened earlier.
    var scrolledTo by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.visitor?.key) {
        val key = state.visitor?.key
        if (key != null && key != scrolledTo) list.animateScrollToItem(VISITOR_PAGES_ITEM)
        scrolledTo = key
    }
    ManageScaffold("Site analytics", onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            val shown = (state.report as? Load.Ready)?.value
            if (state.ranges.isNotEmpty() && shown?.configured != false) {
                FilterChips(
                    state.ranges.map { FilterOption(it.toString(), "$it days") },
                    state.range.toString(),
                    onSelect = { it?.toIntOrNull()?.let(vm::selectRange) },
                    Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
            LoadContent(state.report, vm::load) { response ->
                val report = response.report
                if (response.configured && report != null) Report(report, state, vm, list) else NotConnected()
            }
        }
    }
}

@Composable
private fun NotConnected() = MessageState(
    Icons.Rounded.Analytics,
    "Google Analytics is not connected",
    "Visitor numbers will show here once Google Analytics is set up on the website.",
)

private const val VISITOR_PAGES_ITEM = 3

@Composable
private fun Report(
    report: AnalyticsReport,
    state: SiteAnalyticsState,
    vm: SiteAnalyticsViewModel,
    list: LazyListState,
) {
    var refreshing by remember { mutableStateOf(false) }
    PullToRefreshBox(refreshing, { refreshing = true; vm.reload().invokeOnCompletion { refreshing = false } }) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { FigureGrid(figures(report.summary)) }
            item { PagesCard(report.pages) }
            item { VisitorsCard(report.visitors, vm::openVisitor) }
            state.visitor?.let { item { VisitorPagesCard(it, state.visitorPages, vm::openVisitor, vm::clearVisitor) } }
            item { AudienceCard(report.audience) }
        }
    }
}

private fun figures(summary: AnalyticsSummary) = listOf(
    Figure("Active users", formatCount(summary.activeUsers)),
    Figure("Sessions (visits)", formatCount(summary.sessions)),
    Figure("Page views", formatCount(summary.pageViews)),
    Figure("New users", formatCount(summary.newUsers)),
)

@Composable
private fun PagesCard(pages: List<AnalyticsPage>) = DetailCard("Most visited pages") {
    Table(listOf("Page", "Views", "Users"), pages, "No page views in this period.") { page ->
        TableRow(listOf(page.views, page.users)) { PathText(page.path) }
    }
}

@Composable
private fun VisitorsCard(
    visitors: List<AnalyticsVisitor>,
    onOpen: (AnalyticsVisitor) -> Unit,
) = DetailCard("Visitors") {
    Table(listOf("Visitor", "Sessions", "Page views"), visitors, "No visits in this period.") { visitor ->
        val open = if (visitor.signedIn) Modifier.clickable { onOpen(visitor) } else Modifier
        TableRow(listOf(visitor.sessions, visitor.pageViews), open.heightIn(min = 48.dp)) {
            val muted = MaterialTheme.colorScheme.onSurfaceVariant
            Text(
                visitorName(visitor),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (visitor.signedIn) FontWeight.Medium else null,
                color = if (visitor.signedIn) MaterialTheme.colorScheme.primary else muted,
            )
            if (visitor.name != null && visitor.email != null) {
                Text(visitor.email, style = MaterialTheme.typography.bodySmall, color = muted)
            }
        }
    }
}

internal fun visitorName(visitor: AnalyticsVisitor): String = when {
    !visitor.signedIn -> "Guest (not signed in)"
    else -> visitor.name ?: visitor.email ?: "Account no longer exists"
}

@Composable
private fun VisitorPagesCard(
    visitor: AnalyticsVisitor,
    pages: Load<List<VisitorPage>>,
    onRetry: (AnalyticsVisitor) -> Unit,
    onClear: () -> Unit,
) = DetailCard("Pages viewed by ${visitor.name ?: visitor.email ?: visitor.key}") {
    TextButton(onClear, contentPadding = PaddingValues(0.dp)) { Text("Clear visitor filter") }
    LoadContent(pages, { onRetry(visitor) }) { viewed ->
        Table(listOf("Page", "Views"), viewed, "No page views for this visitor in the selected period.") { page ->
            TableRow(listOf(page.views)) { PathText(page.path) }
        }
    }
}

@Composable
private fun AudienceCard(audience: List<AnalyticsAudience>) = DetailCard("Country and device") {
    Table(listOf("Country", "Sessions"), audience, "No audience data in this period.") { row ->
        TableRow(listOf(row.sessions)) {
            Text(row.country, style = MaterialTheme.typography.bodyMedium)
            Text(
                row.device.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
