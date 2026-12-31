package com.darsequran.academy.data.staff.analytics

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

const val DEFAULT_ANALYTICS_RANGE = 28

@Serializable
data class AnalyticsSummary(
    val activeUsers: Int = 0,
    val sessions: Int = 0,
    val pageViews: Int = 0,
    val newUsers: Int = 0,
)

@Serializable data class AnalyticsPage(val path: String, val views: Int = 0, val users: Int = 0)

@Serializable
data class AnalyticsVisitor(
    val key: String = "",
    val userId: String? = null,
    val name: String? = null,
    val email: String? = null,
    val sessions: Int = 0,
    val pageViews: Int = 0,
) {
    val signedIn get() = userId != null
}

@Serializable data class AnalyticsAudience(val country: String, val device: String, val sessions: Int = 0)
@Serializable data class VisitorPage(val path: String, val views: Int = 0)

@Serializable
data class AnalyticsReport(
    val summary: AnalyticsSummary = AnalyticsSummary(),
    val pages: List<AnalyticsPage> = emptyList(),
    val visitors: List<AnalyticsVisitor> = emptyList(),
    val audience: List<AnalyticsAudience> = emptyList(),
)

// `report` is null when the server has no Google Analytics; `visitorPages` is null unless a visitor was asked for.
@Serializable
data class AnalyticsResponse(
    val configured: Boolean = false,
    val range: Int = DEFAULT_ANALYTICS_RANGE,
    val ranges: List<Int> = emptyList(),
    val report: AnalyticsReport? = null,
    val visitorPages: List<VisitorPage>? = null,
)

interface AnalyticsApi {
    @GET("admin/analytics")
    suspend fun analytics(@Query("range") range: Int, @Query("user") visitorKey: String?): AnalyticsResponse
}
