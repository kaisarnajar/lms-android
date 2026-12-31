package com.darsequran.academy.ui.manage.analytics

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable data object SiteAnalyticsRoute

fun NavGraphBuilder.analyticsGraph(nav: NavHostController) {
    composable<SiteAnalyticsRoute> { SiteAnalyticsScreen(nav::popBackStack) }
}
