package com.khazena.khazena.feature.review.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

@Serializable
/** [rating] pre-picks stars when the review starts from a tapped star (Figma 07b); 0 leaves them empty. */
data class WriteReviewRoute(val storeId: String, val rating: Int = 0)

fun NavGraphBuilder.reviewGraph(onClose: () -> Unit, onSeeAllReviews: (storeId: String) -> Unit, onBackToHome: () -> Unit) {
    composable<WriteReviewRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { entry ->
        WriteReviewRoot(onClose, { onSeeAllReviews(entry.toRoute<WriteReviewRoute>().storeId) }, onBackToHome)
    }
}
