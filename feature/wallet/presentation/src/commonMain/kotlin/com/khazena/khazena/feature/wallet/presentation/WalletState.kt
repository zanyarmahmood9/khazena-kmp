package com.khazena.khazena.feature.wallet.presentation

import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.wallet.domain.Wallet
import kotlinx.datetime.LocalDate

data class WalletState(
    val content: ContentState<Wallet> = ContentState(),
    val today: LocalDate = LocalDate(1970, 1, 1),
)
