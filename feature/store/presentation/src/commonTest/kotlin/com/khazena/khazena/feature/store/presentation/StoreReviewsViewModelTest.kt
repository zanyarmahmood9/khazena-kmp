package com.khazena.khazena.feature.store.presentation

import androidx.lifecycle.SavedStateHandle
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.store.domain.AvatarTone
import com.khazena.khazena.feature.store.domain.Review
import com.khazena.khazena.feature.store.domain.ReviewPage
import com.khazena.khazena.feature.store.domain.ReviewSort
import com.khazena.khazena.feature.store.domain.Store
import com.khazena.khazena.feature.store.domain.StoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class StoreReviewsViewModelTest {

    private class FakeRepository : StoreRepository {
        val requests = mutableListOf<Pair<ReviewSort, String?>>()
        var failNext = false

        override suspend fun getStore(id: String): Result<Store, DataError> = Result.Error(DataError.Network.NOT_FOUND)

        // 45 reviews in pages of 20: cursors "20", "40", then the end.
        override suspend fun getReviews(storeId: String, sort: ReviewSort, cursor: String?, limit: Int): Result<ReviewPage, DataError> {
            requests += sort to cursor
            if (failNext) {
                failNext = false
                return Result.Error(DataError.Network.NO_INTERNET)
            }
            val from = cursor?.toInt() ?: 0
            val until = minOf(from + limit, 45)
            return Result.Success(ReviewPage((from until until).map(::review), until.takeIf { it < 45 }?.toString()))
        }

        override val reviewsChanged = emptyFlow<Unit>()

        private fun review(i: Int) = Review("r$i", "A", "A", AvatarTone.Sun, LocalizedText("", "", ""), i, 5, LocalizedText("", "", ""), 0)
    }

    private val repository = FakeRepository()
    private lateinit var viewModel: StoreReviewsViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = StoreReviewsViewModel(repository, SavedStateHandle(mapOf("storeId" to "azmar", "sort" to ReviewSort.Highest.name)))
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.collectState() =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

    private fun loadedCount() = (viewModel.state.value.reviews as LoadState.Data).value.size

    @Test
    fun startsOnTheSortPassedFromTheStore() = runTest {
        collectState()
        assertEquals(ReviewSort.Highest, viewModel.state.value.sort)
        assertEquals(ReviewSort.Highest to null, repository.requests.single())
        assertEquals(20, loadedCount())
    }

    @Test
    fun loadMoreAppendsUntilTheEnd() = runTest {
        collectState()
        viewModel.onAction(StoreReviewsAction.OnLoadMore)
        viewModel.onAction(StoreReviewsAction.OnLoadMore)
        assertEquals(45, loadedCount())
        assertTrue(viewModel.state.value.endReached)

        viewModel.onAction(StoreReviewsAction.OnLoadMore)
        assertEquals(3, repository.requests.size)
    }

    @Test
    fun failedLoadMoreKeepsReviewsAndRetries() = runTest {
        collectState()
        repository.failNext = true
        viewModel.onAction(StoreReviewsAction.OnLoadMore)
        assertTrue(viewModel.state.value.loadMoreFailed)
        assertEquals(20, loadedCount())

        viewModel.onAction(StoreReviewsAction.OnLoadMore)
        assertFalse(viewModel.state.value.loadMoreFailed)
        assertEquals(40, loadedCount())
    }

    @Test
    fun changingSortStartsAgainFromTheFirstPage() = runTest {
        collectState()
        viewModel.onAction(StoreReviewsAction.OnLoadMore)
        viewModel.onAction(StoreReviewsAction.OnSortClick(ReviewSort.Lowest))
        assertEquals(ReviewSort.Lowest to null, repository.requests.last())
        assertEquals(20, loadedCount())
    }

    @Test
    fun failedFirstPageIsAnErrorState() = runTest {
        repository.failNext = true
        collectState()
        assertIs<LoadState.Error>(viewModel.state.value.reviews)
        viewModel.onAction(StoreReviewsAction.OnRetry)
        assertEquals(20, loadedCount())
    }
}
