package com.khazena.khazena.feature.review.presentation

import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.review.domain.PriceCheck
import com.khazena.khazena.feature.review.domain.ReviewableVisit

data class WriteReviewState(
    val visit: ContentState<ReviewableVisit> = ContentState(),
    val rating: Int = 0,
    val priceCheck: PriceCheck? = null,
    val text: String = "",
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
) {
    val canSubmit: Boolean get() = rating > 0 && !isSubmitting
}

sealed interface WriteReviewAction {
    data class OnRatingClick(val rating: Int) : WriteReviewAction
    data class OnPriceCheckClick(val answer: PriceCheck) : WriteReviewAction
    data class OnTextChange(val text: String) : WriteReviewAction
    data object OnSubmitClick : WriteReviewAction
    data object OnCloseClick : WriteReviewAction
    data object OnSeeAllReviewsClick : WriteReviewAction
    data object OnBackToHomeClick : WriteReviewAction
    data object OnRetry : WriteReviewAction
}

sealed interface WriteReviewEvent {
    data class ShowMessage(val message: UiText) : WriteReviewEvent
}
