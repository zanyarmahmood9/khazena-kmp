package com.khazena.khazena.feature.wallet.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.wallet.domain.PaymentReceipt
import com.khazena.khazena.feature.wallet.domain.Visit
import com.khazena.khazena.feature.wallet.domain.WalletRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.seconds

// Ids are read by key rather than toRoute(), which needs an Android Bundle and so breaks host tests.
class VisitReceiptViewModel(repository: WalletRepository, savedStateHandle: SavedStateHandle) : ViewModel() {
    private val id: String = checkNotNull(savedStateHandle[VisitReceiptRoute::visitId.name])
    private val loader = ContentLoader(viewModelScope, isEmpty = { false }, onRefreshFailed = {}, fetch = { repository.getVisit(id) })
    val state: StateFlow<ContentState<Visit>> = loader.state
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ContentState())

    fun retry() = loader.load()
}

class PaymentReceiptViewModel(repository: WalletRepository, savedStateHandle: SavedStateHandle) : ViewModel() {
    private val id: String = checkNotNull(savedStateHandle[PaymentReceiptRoute::paymentId.name])
    private val loader = ContentLoader(viewModelScope, isEmpty = { false }, onRefreshFailed = {}, fetch = { repository.getPayment(id) })
    val state: StateFlow<ContentState<PaymentReceipt>> = loader.state
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ContentState())

    fun retry() = loader.load()
}
