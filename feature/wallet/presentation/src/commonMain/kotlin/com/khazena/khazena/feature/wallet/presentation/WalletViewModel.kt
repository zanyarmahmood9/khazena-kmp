package com.khazena.khazena.feature.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.feature.wallet.domain.WalletRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

class WalletViewModel(
    repository: WalletRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val messages = Channel<UiText>()
    val events = messages.receiveAsFlow()

    private val wallet = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = { messages.send(it) },
        fetch = repository::getWallet,
    )

    init {
        repository.membershipChanges.onEach { wallet.refresh() }.launchIn(viewModelScope)
    }

    val state = wallet.state
        .map { WalletState(it, today()) }
        .onStart { wallet.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), WalletState())

    fun onAction(action: WalletAction) {
        when (action) {
            WalletAction.OnRetry -> wallet.load()
            WalletAction.OnRefresh -> wallet.refresh()
            else -> Unit
        }
    }
}
