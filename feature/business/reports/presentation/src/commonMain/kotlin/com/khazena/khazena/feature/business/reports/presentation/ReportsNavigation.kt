package com.khazena.khazena.feature.business.reports.presentation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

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
    pushed<ReportReviewsRoute> { ReportReviewsRoot(onBack) }
    pushed<PriceReportRoute> { PriceReportRoot(onBack, onEditService, onContactSupport) }
}

private inline fun <reified T : Any> NavGraphBuilder.pushed(noinline content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit) =
    composable<T>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
        content = content,
    )

/** Every pushed B04 screen, so the business shell slides out under them. */
fun NavDestination.isReportScreen(): Boolean = hasRoute<ReportReviewsRoute>() || hasRoute<PriceReportRoute>()
