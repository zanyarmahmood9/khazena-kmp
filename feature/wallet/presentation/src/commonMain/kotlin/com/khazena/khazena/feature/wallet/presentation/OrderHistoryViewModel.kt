package com.khazena.khazena.feature.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.wallet.domain.OrderHistory
import com.khazena.khazena.feature.wallet.domain.Visit
import com.khazena.khazena.feature.wallet.domain.VisitCategory
import com.khazena.khazena.feature.wallet.domain.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.seconds

data class OrderHistoryState(
    val content: ContentState<OrderHistory> = ContentState(),
    /** Null is "All". */
    val categoryId: String? = null,
)

/** One month's visits under its heading (Figma 05d). */
data class VisitMonth(val firstDay: LocalDate, val savedIqd: Long, val visits: List<Visit>)

val OrderHistory.categories: List<VisitCategory> get() = visits.map { it.category }.distinctBy { it.id }

fun OrderHistory.months(categoryId: String?): List<VisitMonth> = visits
    .filter { categoryId == null || it.category.id == categoryId }
    .groupBy { LocalDate(it.date.year, it.date.month, 1) }
    .map { (month, visits) -> VisitMonth(month, visits.sumOf { it.savedIqd }, visits) }

sealed interface OrderHistoryAction {
    data object OnBack : OrderHistoryAction
    data object OnRetry : OrderHistoryAction
    data object OnRefresh : OrderHistoryAction
    data class OnCategoryClick(val id: String?) : OrderHistoryAction
    data class OnVisitClick(val id: String) : OrderHistoryAction
}

class OrderHistoryViewModel(repository: WalletRepository) : ViewModel() {

    private val history = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it.visits.isEmpty() },
        onRefreshFailed = {},
        fetch = repository::getOrderHistory,
    )

    private val category = MutableStateFlow<String?>(null)

    val state = combine(history.state, category, ::OrderHistoryState)
        .onStart { history.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), OrderHistoryState())

    fun onAction(action: OrderHistoryAction) {
        when (action) {
            OrderHistoryAction.OnRetry -> history.load()
            OrderHistoryAction.OnRefresh -> history.refresh()
            is OrderHistoryAction.OnCategoryClick -> category.value = action.id
            OrderHistoryAction.OnBack, is OrderHistoryAction.OnVisitClick -> Unit
        }
    }
}
