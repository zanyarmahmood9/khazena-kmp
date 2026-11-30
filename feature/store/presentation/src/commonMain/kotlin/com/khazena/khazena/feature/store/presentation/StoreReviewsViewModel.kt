package com.khazena.khazena.feature.store.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.store.domain.Review
import com.khazena.khazena.feature.store.domain.ReviewSort
import com.khazena.khazena.feature.store.domain.StoreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private data class Paging(
    val reviews: LoadState<List<Review>> = LoadState.Loading,
    val cursor: String? = null,
    val endReached: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreFailed: Boolean = false,
)

class StoreReviewsViewModel(
    private val repository: StoreRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Read by key rather than toRoute(), which needs an Android Bundle and so breaks host tests.
    private val storeId: String = checkNotNull(savedStateHandle[StoreReviewsRoute::storeId.name])
    private val sortKey = StoreReviewsRoute::sort.name
    private val sort = savedStateHandle.getStateFlow(sortKey, ReviewSort.Recent.name)

    private val paging = MutableStateFlow(Paging())
    private var pageJob: Job? = null
    private var started = false

    private val store = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = {},
        fetch = { repository.getStore(storeId) },
    )

    val state = combine(store.state, sort, paging) { store, sort, paging ->
        StoreReviewsState(store, ReviewSort.valueOf(sort), paging.reviews, paging.isLoadingMore, paging.loadMoreFailed, paging.endReached)
    }
        .onStart {
            store.loadOnce()
            if (!started) {
                started = true
                loadFirstPage()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), StoreReviewsState())

    fun onAction(action: StoreReviewsAction) {
        when (action) {
            is StoreReviewsAction.OnSortClick -> if (action.sort.name != sort.value) {
                savedStateHandle[sortKey] = action.sort.name
                loadFirstPage()
            }
            StoreReviewsAction.OnLoadMore -> loadMore()
            StoreReviewsAction.OnRetry -> {
                if (store.state.value.content is LoadState.Error) store.load()
                loadFirstPage()
            }
            StoreReviewsAction.OnBackClick -> Unit
        }
    }

    private fun loadFirstPage() {
        pageJob?.cancel()
        paging.value = Paging()
        pageJob = viewModelScope.launch {
            paging.value = when (val result = repository.getReviews(storeId, ReviewSort.valueOf(sort.value), cursor = null)) {
                is Result.Success -> Paging(
                    reviews = if (result.data.reviews.isEmpty()) LoadState.Empty else LoadState.Data(result.data.reviews),
                    cursor = result.data.nextCursor,
                    endReached = result.data.nextCursor == null,
                )
                is Result.Error -> Paging(reviews = LoadState.Error(result.error.toUiText()))
            }
        }
    }

    private fun loadMore() {
        val current = paging.value
        val loaded = (current.reviews as? LoadState.Data)?.value ?: return
        if (current.isLoadingMore || current.endReached) return
        paging.update { it.copy(isLoadingMore = true, loadMoreFailed = false) }
        pageJob = viewModelScope.launch {
            when (val result = repository.getReviews(storeId, ReviewSort.valueOf(sort.value), current.cursor)) {
                is Result.Success -> paging.update {
                    it.copy(
                        reviews = LoadState.Data(loaded + result.data.reviews),
                        cursor = result.data.nextCursor,
                        endReached = result.data.nextCursor == null,
                        isLoadingMore = false,
                    )
                }
                is Result.Error -> paging.update { it.copy(isLoadingMore = false, loadMoreFailed = true) }
            }
        }
    }
}
