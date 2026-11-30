package com.khazena.khazena.core.data.demo

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SubmittedReview(
    val storeId: String,
    val author: String,
    val initials: String,
    val rating: Int,
    val text: String,
    val savedIqd: Long,
)

// shortcut: lets the fake review repository hand new reviews to the fake store repository without the features
// depending on each other. In memory only; delete once reviews come from the API.
class DemoReviewLedger {
    private val _reviews = MutableStateFlow(emptyList<SubmittedReview>())
    val reviews: StateFlow<List<SubmittedReview>> = _reviews.asStateFlow()

    fun add(review: SubmittedReview) = _reviews.update { listOf(review) + it }

    fun forStore(storeId: String): List<SubmittedReview> = _reviews.value.filter { it.storeId == storeId }
}
