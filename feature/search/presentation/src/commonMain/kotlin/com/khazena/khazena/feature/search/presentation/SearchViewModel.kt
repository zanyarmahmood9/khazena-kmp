package com.khazena.khazena.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.search.domain.RecentSearchRepository
import com.khazena.khazena.feature.search.domain.SearchFilters
import com.khazena.khazena.feature.search.domain.SearchRepository
import com.khazena.khazena.feature.search.domain.SearchResults
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val QUERY_KEY = "query"
private val SEARCH_DEBOUNCE = 350.milliseconds

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: SearchRepository,
    private val recentSearches: RecentSearchRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val query = savedStateHandle.getStateFlow(QUERY_KEY, "")
    private val filters = MutableStateFlow(SearchFilters())
    private val results = MutableStateFlow<LoadState<SearchResults>>(LoadState.Loading)
    // Bumped by Retry so the same query and filters run again.
    private val attempt = MutableStateFlow(0)

    private val start = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = {},
        fetch = repository::getStart,
    )

    val state = combine(
        combine(query, start.state, recentSearches.recent, ::Triple),
        filters,
        results,
    ) { (query, start, recent), filters, results ->
        SearchState(query, start, recent, filters, results)
    }
        .onStart { start.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), SearchState())

    init {
        viewModelScope.launch {
            combine(query.map { it.trim() }.distinctUntilChanged().debounce(SEARCH_DEBOUNCE), filters, attempt) { q, f, _ -> q to f }
                .collectLatest { (q, f) ->
                    if (q.isEmpty()) return@collectLatest
                    results.value = LoadState.Loading
                    results.value = when (val found = repository.search(q, f)) {
                        is Result.Success -> if (found.data.count == 0) LoadState.Empty else LoadState.Data(found.data)
                        is Result.Error -> LoadState.Error(found.error.toUiText())
                    }
                }
        }
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.OnQueryChange -> {
                if (query.value.isBlank()) clearResults()
                savedStateHandle[QUERY_KEY] = action.query
            }
            is SearchAction.OnSearchTerm -> {
                if (action.term.trim() != query.value.trim()) clearResults()
                savedStateHandle[QUERY_KEY] = action.term
                remember(action.term)
            }
            is SearchAction.OnResultClick -> remember(query.value)
            is SearchAction.OnRemoveRecent -> viewModelScope.launch { recentSearches.remove(action.term) }
            SearchAction.OnClearRecent -> viewModelScope.launch { recentSearches.clear() }
            SearchAction.OnCancel -> {
                clearResults()
                savedStateHandle[QUERY_KEY] = ""
                filters.value = SearchFilters()
            }
            SearchAction.OnToggleOpenNow -> filters.update { it.copy(openNow = !it.openNow) }
            SearchAction.OnToggleNearest -> filters.update { it.copy(nearestFirst = !it.nearestFirst) }
            SearchAction.OnToggleRated -> filters.update { it.copy(ratedFourPlus = !it.ratedFourPlus) }
            SearchAction.OnRetry -> if (query.value.isBlank()) start.load() else attempt.update { it + 1 }
            is SearchAction.OnCategoryClick, SearchAction.OnSeeAllCategories -> Unit
        }
    }

    // A new search never shows the previous query's places while its own results load.
    private fun clearResults() {
        results.value = LoadState.Loading
    }

    private fun remember(term: String) {
        if (term.isNotBlank()) viewModelScope.launch { recentSearches.add(term) }
    }
}
