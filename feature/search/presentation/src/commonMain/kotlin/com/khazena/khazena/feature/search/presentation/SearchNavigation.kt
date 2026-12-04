package com.khazena.khazena.feature.search.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

fun NavGraphBuilder.searchGraph(onOpenStore: (String) -> Unit, onOpenCategory: (String) -> Unit, onOpenCategories: () -> Unit) {
    composable<SearchRoute> { SearchRoot(onOpenStore, onOpenCategory, onOpenCategories) }
}
