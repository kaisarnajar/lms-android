package com.darsequran.academy.ui.manage.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darsequran.academy.data.ApiResult
import com.darsequran.academy.data.staff.analytics.AnalyticsResponse
import com.darsequran.academy.data.staff.analytics.AnalyticsVisitor
import com.darsequran.academy.data.staff.analytics.DEFAULT_ANALYTICS_RANGE
import com.darsequran.academy.data.staff.analytics.VisitorPage
import com.darsequran.academy.ui.common.Load
import com.darsequran.academy.ui.common.toLoad
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SiteAnalyticsState(
    val range: Int = DEFAULT_ANALYTICS_RANGE,
    val ranges: List<Int> = emptyList(),
    val report: Load<AnalyticsResponse> = Load.Loading,
    val visitor: AnalyticsVisitor? = null,
    val visitorPages: Load<List<VisitorPage>> = Load.Loading,
)

class SiteAnalyticsViewModel(
    private val fetch: suspend (range: Int, visitorKey: String?) -> ApiResult<AnalyticsResponse>,
) : ViewModel() {
    private val _state = MutableStateFlow(SiteAnalyticsState())
    val state: StateFlow<SiteAnalyticsState> = _state
    private var job: Job? = null

    init { reload() }

    fun selectRange(days: Int) {
        if (days == _state.value.range) return
        _state.update { it.copy(range = days) }
        load()
    }

    fun load() {
        _state.update { it.copy(report = Load.Loading, visitorPages = Load.Loading) }
        reload()
    }

    fun reload(): Job = request { result ->
        copy(
            report = result.toLoad(),
            ranges = (result as? ApiResult.Ok)?.value?.ranges ?: ranges,
            visitorPages = result.pages(),
        )
    }

    // The report on screen stays up while this visitor's pages load, and if they fail.
    fun openVisitor(visitor: AnalyticsVisitor) {
        _state.update { it.copy(visitor = visitor, visitorPages = Load.Loading) }
        request { result -> copy(visitorPages = result.pages()) }
    }

    fun clearVisitor() = _state.update { it.copy(visitor = null) }

    private fun request(apply: SiteAnalyticsState.(ApiResult<AnalyticsResponse>) -> SiteAnalyticsState): Job {
        job?.cancel()
        return viewModelScope.launch {
            val asked = _state.value
            val result = fetch(asked.range, asked.visitor?.key)
            _state.update { it.apply(result) }
        }.also { job = it }
    }
}

private fun ApiResult<AnalyticsResponse>.pages(): Load<List<VisitorPage>> = when (this) {
    is ApiResult.Ok -> Load.Ready(value.visitorPages.orEmpty())
    is ApiResult.Err -> Load.Failed(message)
}
