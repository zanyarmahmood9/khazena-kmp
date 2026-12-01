package com.khazena.khazena.feature.store.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.khazena.khazena.core.domain.saved.SavedPlaces
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.feature.store.domain.StoreRepository
import com.khazena.khazena.feature.store.domain.ReviewSort
import khazena.feature.store.presentation.generated.resources.Res
import khazena.feature.store.presentation.generated.resources.store_saved_toast
import khazena.feature.store.presentation.generated.resources.store_unsaved_toast
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private const val TAB_KEY = "tab"
private const val QUERY_KEY = "menuQuery"
private const val FILTER_KEY = "menuFilter"
private const val REVIEW_SORT_KEY = "reviewSort"
private const val OPEN_ITEM_KEY = "openItem"

class StoreViewModel(
    repository: StoreRepository,
    private val savedPlaces: SavedPlaces,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val storeId = savedStateHandle.toRoute<StoreDetailRoute>().id

    private val eventChannel = Channel<StoreEvent>()
    val events = eventChannel.receiveAsFlow()

    private val tab = savedStateHandle.getStateFlow(TAB_KEY, StoreTab.Services.name)
    private val query = savedStateHandle.getStateFlow(QUERY_KEY, "")
    // "" = All, "*" = Popular, otherwise a menu section id.
    private val filter = savedStateHandle.getStateFlow(FILTER_KEY, "")
    private val reviewSort = savedStateHandle.getStateFlow(REVIEW_SORT_KEY, ReviewSort.Recent.name)
    private val saved = savedPlaces.ids.map { storeId in it }
    private val savedItems = MutableStateFlow(emptySet<String>())
    private val openItem = savedStateHandle.getStateFlow<String?>(OPEN_ITEM_KEY, null)

    private val store = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = { eventChannel.send(StoreEvent.ShowMessage(it)) },
        fetch = { repository.getStore(storeId) },
    )

    val state = combine(
        combine(store.state, tab, query, ::Triple),
        filter,
        reviewSort,
        combine(saved, savedItems, openItem, ::Triple),
    ) { (store, tab, query), filter, sort, (saved, savedItems, openItem) ->
        StoreState(store, StoreTab.valueOf(tab), query, filter.toMenuFilter(), ReviewSort.valueOf(sort), saved, openItem, savedItems)
    }
        .onStart { store.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), StoreState())

    init {
        // Usually lands while the review screen is still on top, so the new review is already there on return.
        repository.reviewsChanged.onEach { store.refresh() }.launchIn(viewModelScope)
    }

    fun onAction(action: StoreAction) {
        when (action) {
            is StoreAction.OnTabSelect -> savedStateHandle[TAB_KEY] = action.tab.name
            StoreAction.OnSeeContactClick -> savedStateHandle[TAB_KEY] = StoreTab.Info.name
            is StoreAction.OnMenuQueryChange -> savedStateHandle[QUERY_KEY] = action.query
            is StoreAction.OnMenuFilterClick -> savedStateHandle[FILTER_KEY] = action.filter.toKey()
            is StoreAction.OnReviewSortClick -> savedStateHandle[REVIEW_SORT_KEY] = action.sort.name
            StoreAction.OnSaveClick -> {
                val nowSaved = storeId !in savedPlaces.ids.value
                savedPlaces.setSaved(storeId, nowSaved)
                val message = if (nowSaved) Res.string.store_saved_toast else Res.string.store_unsaved_toast
                viewModelScope.launch { eventChannel.send(StoreEvent.ShowMessage(UiText.Resource(message))) }
            }
            is StoreAction.OnMenuItemClick -> savedStateHandle[OPEN_ITEM_KEY] = action.id
            StoreAction.OnItemDismiss -> savedStateHandle[OPEN_ITEM_KEY] = null
            // No toast: the host sits under the sheet's window, so the heart filling in is the feedback.
            is StoreAction.OnItemSaveClick -> savedItems.update { if (action.id in it) it - action.id else it + action.id }
            StoreAction.OnRetry -> store.load()
            StoreAction.OnRefresh -> store.refresh()
            else -> Unit
        }
    }
}

private fun String.toMenuFilter(): MenuFilter = when (this) {
    "" -> MenuFilter.All
    "*" -> MenuFilter.Popular
    else -> MenuFilter.Section(this)
}

private fun MenuFilter.toKey(): String = when (this) {
    MenuFilter.All -> ""
    MenuFilter.Popular -> "*"
    is MenuFilter.Section -> id
}
