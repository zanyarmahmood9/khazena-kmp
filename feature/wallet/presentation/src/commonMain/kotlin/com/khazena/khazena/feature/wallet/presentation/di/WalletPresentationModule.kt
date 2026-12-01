package com.khazena.khazena.feature.wallet.presentation.di

import com.khazena.khazena.feature.wallet.presentation.OrderHistoryViewModel
import com.khazena.khazena.feature.wallet.presentation.PaymentReceiptViewModel
import com.khazena.khazena.feature.wallet.presentation.VisitReceiptViewModel
import com.khazena.khazena.feature.wallet.presentation.WalletViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val walletPresentationModule = module {
    viewModel { WalletViewModel(get()) }
    viewModelOf(::VisitReceiptViewModel)
    viewModelOf(::PaymentReceiptViewModel)
    viewModelOf(::OrderHistoryViewModel)
}
