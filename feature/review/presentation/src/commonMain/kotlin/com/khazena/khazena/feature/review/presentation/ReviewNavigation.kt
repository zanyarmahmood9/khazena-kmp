package com.khazena.khazena.feature.review.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import com.khazena.khazena.core.presentation.navigation.pushedComposable

@Serializable
/** [rating] pre-picks stars when the review starts from a tapped star (Figma 07b); 0 leaves them empty. */
data class WriteReviewRoute(val storeId: String, val rating: Int = 0)

fun NavGraphBuilder.reviewGraph(onClose: () -> Unit, onSeeAllReviews: (storeId: String) -> Unit, onBackToHome: () -> Unit) {
    pushedComposable<WriteReviewRoute> { entry ->
        WriteReviewRoot(onClose, { onSeeAllReviews(entry.toRoute<WriteReviewRoute>().storeId) }, onBackToHome)
    }
}
