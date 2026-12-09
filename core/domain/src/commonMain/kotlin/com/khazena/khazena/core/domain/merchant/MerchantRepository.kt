package com.khazena.khazena.core.domain.merchant

import kotlinx.coroutines.flow.StateFlow

/** Where the signed-in merchant's store is: waiting for approval, live with no visits yet, or trading. */
enum class MerchantStage { InReview, FirstDay, Live }

interface MerchantRepository {
    val stage: StateFlow<MerchantStage>
    /** Debug builds step through every stage to preview B01a, B01b and B01. */
    fun showNextDemoStage()
    /** B05i: the store leaves Khazena; opening a business again starts a new application. */
    fun closeStore()
}
