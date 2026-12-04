package com.khazena.khazena.feature.store.presentation

import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.store.domain.Review
import com.khazena.khazena.feature.store.domain.ReviewSort
import com.khazena.khazena.feature.store.domain.Store

data class StoreReviewsState(
    val store: ContentState<Store> = ContentState(),
    val sort: ReviewSort = ReviewSort.Recent,
    val reviews: LoadState<List<Review>> = LoadState.Loading,
    val isLoadingMore: Boolean = false,
    val loadMoreFailed: Boolean = false,
    val endReached: Boolean = false,
)

sealed interface StoreReviewsAction {
    data class OnSortClick(val sort: ReviewSort) : StoreReviewsAction
    data object OnLoadMore : StoreReviewsAction
    data object OnRetry : StoreReviewsAction
    data object OnBackClick : StoreReviewsAction
}
