package com.darsequran.academy.ui.manage.analytics

import com.darsequran.academy.data.ApiResult
import com.darsequran.academy.data.staff.analytics.AnalyticsReport
import com.darsequran.academy.data.staff.analytics.AnalyticsResponse
import com.darsequran.academy.data.staff.analytics.AnalyticsVisitor
import com.darsequran.academy.data.staff.analytics.VisitorPage
import com.darsequran.academy.testing.MainDispatcherRule
import com.darsequran.academy.ui.common.Load
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SiteAnalyticsViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val ali = AnalyticsVisitor(key = "u1", userId = "u1", name = "Ali")
    private val pages = listOf(VisitorPage("/courses", 4))
    private val asked = mutableListOf<Pair<Int, String?>>()

    private fun answer(range: Int, visitor: String?) = ApiResult.Ok(
        AnalyticsResponse(true, range, listOf(7, 28, 90), AnalyticsReport(), pages.takeIf { visitor != null }),
    )

    private fun viewModel() = SiteAnalyticsViewModel { range, visitor ->
        asked += range to visitor
        answer(range, visitor)
    }

    @Test
    fun startsOnTheWebsitesRangeAndAsksAgainOnlyForANewOne() {
        val vm = viewModel()
        assertEquals(listOf(7, 28, 90), vm.state.value.ranges)
        vm.selectRange(28)
        vm.selectRange(7)
        assertEquals(listOf(28 to null, 7 to null), asked)
    }

    @Test
    fun aVisitorsPagesFollowTheRangeUntilCleared() {
        val vm = viewModel()
        vm.openVisitor(ali)
        assertEquals(Load.Ready(pages), vm.state.value.visitorPages)
        vm.selectRange(90)
        vm.clearVisitor()
        assertNull(vm.state.value.visitor)
        vm.selectRange(7)
        assertEquals(listOf(28 to null, 28 to "u1", 90 to "u1", 7 to null), asked)
    }

    @Test
    fun aNewRangeDoesNotShowTheOldNumbers() {
        val waiting = CompletableDeferred<ApiResult<AnalyticsResponse>>()
        val vm = SiteAnalyticsViewModel { range, visitor ->
            if (range == 28) answer(range, visitor) else waiting.await()
        }
        vm.selectRange(7)
        assertEquals(Load.Loading, vm.state.value.report)
        waiting.complete(ApiResult.Err("Could not load the reports.", 502))
        assertEquals(Load.Failed("Could not load the reports."), vm.state.value.report)
        assertEquals("the pills stay", listOf(7, 28, 90), vm.state.value.ranges)
    }

    @Test
    fun aFailedVisitorKeepsTheReport() {
        val vm = SiteAnalyticsViewModel { range, visitor ->
            if (visitor == null) answer(range, null) else ApiResult.Err("No connection.")
        }
        vm.openVisitor(ali)
        assertTrue(vm.state.value.report is Load.Ready)
        assertEquals(Load.Failed("No connection."), vm.state.value.visitorPages)
    }
}
