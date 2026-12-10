package com.khazena.khazena.feature.review.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.onFailure
import com.khazena.khazena.core.domain.onSuccess
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.review.domain.PriceCheck
import com.khazena.khazena.feature.review.domain.REVIEW_MAX_LENGTH
import com.khazena.khazena.feature.review.domain.ReviewDraft
import com.khazena.khazena.feature.review.domain.ReviewRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private const val RATING_KEY = "rating"
private const val PRICE_KEY = "priceCheck"
private const val TEXT_KEY = "text"
private const val SUBMITTED_KEY = "submitted"

class WriteReviewViewModel(
    private val repository: ReviewRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Read by key rather than toRoute(), which needs an Android Bundle and so breaks host tests.
    private val storeId: String = checkNotNull(savedStateHandle[WriteReviewRoute::storeId.name])

    private val eventChannel = Channel<WriteReviewEvent>()
    val events = eventChannel.receiveAsFlow()

    private val rating = savedStateHandle.getStateFlow(RATING_KEY, savedStateHandle[WriteReviewRoute::rating.name] ?: 0)
    private val priceCheck = savedStateHandle.getStateFlow<String?>(PRICE_KEY, null)
    private val text = savedStateHandle.getStateFlow(TEXT_KEY, "")
    private val submitted = savedStateHandle.getStateFlow(SUBMITTED_KEY, false)
    private val submitting = MutableStateFlow(false)

    private val visit = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = { eventChannel.send(WriteReviewEvent.ShowMessage(it)) },
        fetch = { repository.getReviewableVisit(storeId) },
    )

    val state = combine(
        combine(visit.state, rating, priceCheck, ::Triple),
        text,
        submitting,
        submitted,
    ) { (visit, rating, price), text, submitting, submitted ->
        WriteReviewState(visit, rating, price?.let(PriceCheck::valueOf), text, submitting, submitted)
    }
        .onStart { visit.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), WriteReviewState())

    fun onAction(action: WriteReviewAction) {
        when (action) {
            is WriteReviewAction.OnRatingClick -> savedStateHandle[RATING_KEY] = action.rating.coerceIn(1, 5)
            is WriteReviewAction.OnPriceCheckClick -> savedStateHandle[PRICE_KEY] = action.answer.name
            is WriteReviewAction.OnTextChange -> savedStateHandle[TEXT_KEY] = action.text.take(REVIEW_MAX_LENGTH)
            WriteReviewAction.OnSubmitClick -> submit()
            WriteReviewAction.OnRetry -> visit.load()
            else -> Unit
        }
    }

    private fun submit() {
        val current = state.value
        if (!current.canSubmit) return
        submitting.value = true
        viewModelScope.launch {
            repository.submit(ReviewDraft(storeId, current.rating, current.priceCheck, current.text.trim()))
                .onSuccess { savedStateHandle[SUBMITTED_KEY] = true }
                .onFailure { eventChannel.send(WriteReviewEvent.ShowMessage(it.toUiText())) }
            submitting.value = false
        }
    }
}
