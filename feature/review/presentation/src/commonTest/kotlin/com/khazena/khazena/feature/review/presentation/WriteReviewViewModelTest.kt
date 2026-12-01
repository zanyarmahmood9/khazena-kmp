package com.khazena.khazena.feature.review.presentation

import androidx.lifecycle.SavedStateHandle
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.feature.review.domain.PriceCheck
import com.khazena.khazena.feature.review.domain.REVIEW_MAX_LENGTH
import com.khazena.khazena.feature.review.domain.ReviewDraft
import com.khazena.khazena.feature.review.domain.ReviewRepository
import com.khazena.khazena.feature.review.domain.ReviewableVisit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class WriteReviewViewModelTest {

    private class FakeReviewRepository : ReviewRepository {
        var submitResult: EmptyResult<DataError> = Result.Success(Unit)
        val submitted = mutableListOf<ReviewDraft>()
        override suspend fun getReviewableVisit(storeId: String): Result<ReviewableVisit, DataError> = Result.Success(
            ReviewableVisit(storeId, LocalizedText("", "Azmar Grill", ""), null, LocalizedText("", "Today", ""), 21_000, 9_000, 30, "Bandy K.", "BK"),
        )
        override suspend fun submit(draft: ReviewDraft): EmptyResult<DataError> {
            submitted += draft
            return submitResult
        }
    }

    private val repository = FakeReviewRepository()
    private lateinit var viewModel: WriteReviewViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = WriteReviewViewModel(repository, SavedStateHandle(mapOf("storeId" to "azmar")))
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.collectState() =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }

    @Test
    fun ratingPickedOnTheVisitSheetCarriesOver() = runTest {
        val fromSheet = WriteReviewViewModel(repository, SavedStateHandle(mapOf("storeId" to "azmar", "rating" to 4)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { fromSheet.state.collect {} }
        assertEquals(4, fromSheet.state.value.rating)
        assertTrue(fromSheet.state.value.canSubmit)
    }

    @Test
    fun cannotSubmitWithoutARating() = runTest {
        collectState()
        viewModel.onAction(WriteReviewAction.OnSubmitClick)
        assertFalse(viewModel.state.value.canSubmit)
        assertTrue(repository.submitted.isEmpty())
    }

    @Test
    fun textIsCappedAtTheLimit() = runTest {
        collectState()
        viewModel.onAction(WriteReviewAction.OnTextChange("a".repeat(REVIEW_MAX_LENGTH + 20)))
        assertEquals(REVIEW_MAX_LENGTH, viewModel.state.value.text.length)
    }

    @Test
    fun submitSendsTheDraftAndShowsThanks() = runTest {
        collectState()
        viewModel.onAction(WriteReviewAction.OnRatingClick(4))
        viewModel.onAction(WriteReviewAction.OnPriceCheckClick(PriceCheck.Different))
        viewModel.onAction(WriteReviewAction.OnTextChange("  Good food  "))
        viewModel.onAction(WriteReviewAction.OnSubmitClick)

        assertEquals(ReviewDraft("azmar", 4, PriceCheck.Different, "Good food"), repository.submitted.single())
        assertTrue(viewModel.state.value.isSubmitted)
    }

    @Test
    fun failedSubmitStaysOnTheFormWithAMessage() = runTest {
        collectState()
        val events = mutableListOf<WriteReviewEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.collect { events += it } }
        repository.submitResult = Result.Error(DataError.Network.NO_INTERNET)

        viewModel.onAction(WriteReviewAction.OnRatingClick(5))
        viewModel.onAction(WriteReviewAction.OnSubmitClick)

        assertFalse(viewModel.state.value.isSubmitted)
        assertFalse(viewModel.state.value.isSubmitting)
        assertIs<WriteReviewEvent.ShowMessage>(events.single())
        assertNull(viewModel.state.value.priceCheck)
    }
}
