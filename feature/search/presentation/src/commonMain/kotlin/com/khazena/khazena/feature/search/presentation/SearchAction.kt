package com.khazena.khazena.feature.search.presentation

sealed interface SearchAction {
    data class OnQueryChange(val query: String) : SearchAction
    /** Keyboard search, or a recent/trending/suggested term: searches it now and remembers it. */
    data class OnSearchTerm(val term: String) : SearchAction
    data class OnRemoveRecent(val term: String) : SearchAction
    data object OnClearRecent : SearchAction
    data object OnCancel : SearchAction
    data object OnToggleOpenNow : SearchAction
    data object OnToggleNearest : SearchAction
    data object OnToggleRated : SearchAction
    data class OnResultClick(val storeId: String) : SearchAction
    data class OnCategoryClick(val id: String) : SearchAction
    data object OnSeeAllCategories : SearchAction
    data object OnRetry : SearchAction
}
