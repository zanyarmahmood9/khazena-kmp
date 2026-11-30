package com.khazena.khazena.feature.review.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

@Serializable
data class WriteReviewRoute(val storeId: String)

fun NavGraphBuilder.reviewGraph(onClose: () -> Unit, onSeeAllReviews: () -> Unit, onBackToHome: () -> Unit) {
    composable<WriteReviewRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) {
        WriteReviewRoot(onClose, onSeeAllReviews, onBackToHome)
    }
}
