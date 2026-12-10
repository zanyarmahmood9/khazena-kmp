package com.khazena.khazena.feature.store.presentation

import androidx.navigation.NavGraphBuilder
import com.khazena.khazena.feature.store.domain.ReviewSort
import kotlinx.serialization.Serializable
import com.khazena.khazena.core.presentation.navigation.pushedComposable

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
    pushedComposable<StoreDetailRoute> {
        StoreRoot(onBack, onScanMe, onWriteReview, onShowAllReviews)
    }
    pushedComposable<StoreReviewsRoute> {
        StoreReviewsRoot(onBack)
    }
}
