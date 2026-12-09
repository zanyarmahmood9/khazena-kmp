package com.khazena.khazena.core.data.merchant

import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.merchant.MerchantStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// shortcut: in memory and starts live; replace with the merchant's approval status from Supabase.
class FakeMerchantRepository : MerchantRepository {
    private val _stage = MutableStateFlow(MerchantStage.Live)
    override val stage: StateFlow<MerchantStage> = _stage.asStateFlow()

    override fun closeStore() = _stage.update { MerchantStage.InReview }

    override fun showNextDemoStage() = _stage.update { MerchantStage.entries[(it.ordinal + 1) % MerchantStage.entries.size] }
}
