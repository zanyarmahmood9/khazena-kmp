package com.khazena.khazena.feature.search.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow

const val MAX_RECENT_SEARCHES = 8

/** [matchedItem] is the menu item or service the query hit, shown in the row's meta line ("Grill · Mixed kebab platter"). */
data class SearchResult(
    val storeId: String,
    val name: LocalizedText,
    val category: LocalizedText,
    val matchedItem: LocalizedText?,
    val photoKey: String,
    val rating: Double,
    val reviewCount: Int,
    val discountPercent: Int,
    val distanceKm: Double,
    val isOpenNow: Boolean,
)

/** [topMatch] is a place whose name matches the query; [others] are the rest, highest discount first unless sorted by distance. */
data class SearchResults(val topMatch: SearchResult?, val others: List<SearchResult>) {
    val count: Int get() = others.size + if (topMatch != null) 1 else 0
}

data class SearchFilters(val openNow: Boolean = false, val nearestFirst: Boolean = false, val ratedFourPlus: Boolean = false)

data class TrendingSearch(val term: LocalizedText, val maxDiscountPercent: Int, val placeCount: Int)

data class SearchCategory(val id: String, val name: LocalizedText, val imageKey: String)

data class SearchStart(
    val city: LocalizedText,
    val trending: List<TrendingSearch>,
    val categories: List<SearchCategory>,
    /** Offered on the no-results card (Figma 03c). */
    val suggestions: List<LocalizedText>,
)

interface SearchRepository {
    suspend fun getStart(): Result<SearchStart, DataError>
    suspend fun search(query: String, filters: SearchFilters): Result<SearchResults, DataError>
}

/** Kept on this device only (Figma 03a), newest first. */
interface RecentSearchRepository {
    val recent: Flow<List<String>>
    suspend fun add(term: String)
    suspend fun remove(term: String)
    suspend fun clear()
}
