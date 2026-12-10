package com.khazena.khazena.feature.search.presentation

import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.search.domain.SearchFilters
import com.khazena.khazena.feature.search.domain.SearchResults
import com.khazena.khazena.feature.search.domain.SearchStart

data class SearchState(
    val query: String = "",
    val start: ContentState<SearchStart> = ContentState(),
    val recent: List<String> = emptyList(),
    val filters: SearchFilters = SearchFilters(),
    /** Results for [query]; Empty means nothing matched (Figma 03c). */
    val results: LoadState<SearchResults> = LoadState.Loading,
) {
    val isSearching: Boolean get() = query.isNotBlank()
}
