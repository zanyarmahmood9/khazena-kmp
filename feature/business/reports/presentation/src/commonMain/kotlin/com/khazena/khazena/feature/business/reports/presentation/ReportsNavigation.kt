package com.khazena.khazena.feature.business.reports.presentation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import com.khazena.khazena.core.presentation.navigation.pushedComposable

@Serializable
data object ReportsRoute

@Serializable
data object ReportReviewsRoute

@Serializable
data class PriceReportRoute(val id: String)

/** The Reports tab itself, inside the business shell (B04a, B04d, B04e). */
fun NavGraphBuilder.reportsGraph(
    onOpenReviews: () -> Unit,
    onOpenPriceReport: (String) -> Unit,
    onScanMember: () -> Unit,
    onEditService: (String) -> Unit,
) {
    composable<ReportsRoute> { ReportsRoot(onOpenReviews, onOpenPriceReport, onScanMember, onEditService) }
}

/** Pushed over the business tabs (B04b, B04c). */
fun NavGraphBuilder.reportScreensGraph(
    onBack: () -> Unit,
    onEditService: (String) -> Unit,
    onContactSupport: () -> Unit,
) {
    pushedComposable<ReportReviewsRoute> { ReportReviewsRoot(onBack) }
    pushedComposable<PriceReportRoute> { PriceReportRoot(onBack, onEditService, onContactSupport) }
}

/** Every pushed B04 screen, so the business shell slides out under them. */
fun NavDestination.isReportScreen(): Boolean = hasRoute<ReportReviewsRoute>() || hasRoute<PriceReportRoute>()
