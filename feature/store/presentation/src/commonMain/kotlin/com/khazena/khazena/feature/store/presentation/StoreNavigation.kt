package com.khazena.khazena.feature.store.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import com.khazena.khazena.feature.store.domain.ReviewSort
import kotlinx.serialization.Serializable

@Serializable
data class StoreDetailRoute(val id: String)

@Serializable
data class StoreReviewsRoute(val storeId: String, val sort: String = ReviewSort.Recent.name)

// Lives outside the tab shell: it carries its own sticky checkout bar instead (Figma 02c). Products open as a sheet over it (02f·B).
fun NavGraphBuilder.storeDetailGraph(
    onBack: () -> Unit,
    onScanMe: () -> Unit,
    onWriteReview: (storeId: String) -> Unit,
    onShowAllReviews: (StoreReviewsRoute) -> Unit,
) {
    composable<StoreDetailRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) {
        StoreRoot(onBack, onScanMe, onWriteReview, onShowAllReviews)
    }
    composable<StoreReviewsRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) {
        StoreReviewsRoot(onBack)
    }
}
