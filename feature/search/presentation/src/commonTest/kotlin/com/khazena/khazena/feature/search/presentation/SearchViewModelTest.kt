package com.khazena.khazena.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.search.domain.RecentSearchRepository
import com.khazena.khazena.feature.search.domain.SearchFilters
import com.khazena.khazena.feature.search.domain.SearchRepository
import com.khazena.khazena.feature.search.domain.SearchResult
import com.khazena.khazena.feature.search.domain.SearchResults
import com.khazena.khazena.feature.search.domain.SearchStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    private class FakeSearch : SearchRepository {
        val queries = mutableListOf<Pair<String, SearchFilters>>()
        override suspend fun getStart(): Result<SearchStart, DataError> =
            Result.Success(SearchStart(LocalizedText("", "Sulaymaniyah", ""), emptyList(), emptyList(), emptyList()))

        override suspend fun search(query: String, filters: SearchFilters): Result<SearchResults, DataError> {
            queries += query to filters
            if (query == "sushi") return Result.Success(SearchResults(null, emptyList()))
            val place = SearchResult("azmar", LocalizedText("", "Azmar Grill", ""), LocalizedText("", "Grill", ""), null, "photo_azmar", 4.8, 126, 30, 1.4, true)
            return Result.Success(SearchResults(null, listOf(place)))
        }
    }

    private class FakeRecent : RecentSearchRepository {
        override val recent = MutableStateFlow(emptyList<String>())
        override suspend fun add(term: String) { recent.value = listOf(term) + recent.value }
        override suspend fun remove(term: String) { recent.value = recent.value - term }
        override suspend fun clear() { recent.value = emptyList() }
    }

    private val search = FakeSearch()
    private val recent = FakeRecent()
    private lateinit var viewModel: SearchViewModel

    private fun searchTest(body: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        viewModel = SearchViewModel(search, recent, SavedStateHandle())
        backgroundScope.launch(dispatcher) { viewModel.state.collect {} }
        body()
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun typingSearchesOnceItSettles() = searchTest {
        viewModel.onAction(SearchAction.OnQueryChange("ke"))
        viewModel.onAction(SearchAction.OnQueryChange("kebab"))
        advanceTimeBy(400.milliseconds)

        assertEquals(listOf("kebab"), search.queries.map { it.first })
        assertIs<LoadState.Data<SearchResults>>(viewModel.state.value.results)
        // Typing alone doesn't fill recent searches with half-words.
        assertTrue(recent.recent.value.isEmpty())
    }

    @Test
    fun aFilterRunsTheSearchAgain() = searchTest {
        viewModel.onAction(SearchAction.OnSearchTerm("kebab"))
        advanceTimeBy(400.milliseconds)
        viewModel.onAction(SearchAction.OnToggleOpenNow)
        advanceTimeBy(400.milliseconds)

        assertEquals(SearchFilters(openNow = true), search.queries.last().second)
        assertEquals(listOf("kebab"), recent.recent.value)
    }

    @Test
    fun nothingFoundIsTheEmptyState() = searchTest {
        viewModel.onAction(SearchAction.OnSearchTerm("sushi"))
        advanceTimeBy(400.milliseconds)
        assertEquals(LoadState.Empty, viewModel.state.value.results)
    }

    @Test
    fun cancelClearsTheQueryAndFilters() = searchTest {
        viewModel.onAction(SearchAction.OnSearchTerm("kebab"))
        viewModel.onAction(SearchAction.OnToggleRated)
        viewModel.onAction(SearchAction.OnCancel)

        assertEquals("", viewModel.state.value.query)
        assertEquals(SearchFilters(), viewModel.state.value.filters)
    }

    @Test
    fun aNewSearchNeverShowsTheLastQuerysPlaces() = searchTest {
        viewModel.onAction(SearchAction.OnSearchTerm("kebab"))
        advanceTimeBy(400.milliseconds)
        assertIs<LoadState.Data<SearchResults>>(viewModel.state.value.results)

        viewModel.onAction(SearchAction.OnCancel)
        viewModel.onAction(SearchAction.OnSearchTerm("shawarma"))

        assertEquals(LoadState.Loading, viewModel.state.value.results)
        advanceTimeBy(400.milliseconds)
        assertEquals("shawarma", search.queries.last().first)
        assertIs<LoadState.Data<SearchResults>>(viewModel.state.value.results)
    }
}
