package com.khazena.khazena.feature.business.reports.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.business.reports.domain.PriceReport
import com.khazena.khazena.feature.business.reports.domain.ReportsRepository
import com.khazena.khazena.feature.business.reports.domain.StoreReviews
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** 0 is every review; 1, 2 and 3 are 5 stars, 4 stars and 3 or less, as on B04b. */
data class ReportReviewsState(val content: ContentState<StoreReviews> = ContentState(), val filter: Int = 0)

class ReportReviewsViewModel(repository: ReportsRepository) : ViewModel() {
    private val messages = Channel<UiText>()
    val messagesFlow = messages.receiveAsFlow()
    private val filter = MutableStateFlow(0)

    private val loader = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it.reviews.isEmpty() },
        onRefreshFailed = { messages.send(it) },
        fetch = repository::getReviews,
    )

    val state = combine(loader.state, filter) { content, filter -> ReportReviewsState(content, filter) }
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ReportReviewsState())

    fun onFilterSelect(index: Int) = filter.update { index }
    fun onRetry() = loader.load()
    fun onRefresh() = loader.refresh()
}

class PriceReportViewModel(repository: ReportsRepository, savedStateHandle: SavedStateHandle) : ViewModel() {
    // Read by key rather than toRoute(), which needs an Android Bundle and so breaks host tests.
    private val id: String = checkNotNull(savedStateHandle[PriceReportRoute::id.name])
    private val messages = Channel<UiText>()
    val messagesFlow = messages.receiveAsFlow()

    private val loader = ContentLoader<PriceReport>(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = { messages.send(it) },
        fetch = { repository.getPriceReport(id) },
    )

    val state = loader.state
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ContentState())

    fun onRetry() = loader.load()
    fun onRefresh() = loader.refresh()
}
