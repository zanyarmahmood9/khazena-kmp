package com.khazena.khazena.feature.business.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.notifications.UnreadNotifications
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.feature.business.home.domain.BusinessHomeRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class BusinessHomeViewModel(
    repository: BusinessHomeRepository,
    private val merchant: MerchantRepository,
    unread: UnreadNotifications,
    private val now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val eventChannel = Channel<BusinessHomeEvent>()
    val events = eventChannel.receiveAsFlow()

    private val loader = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = { eventChannel.send(BusinessHomeEvent.ShowMessage(it)) },
        fetch = repository::getHome,
    )

    init {
        // Approval (or the debug stage switch) changes the whole page.
        merchant.stage.drop(1).onEach { loader.load() }.launchIn(viewModelScope)
    }

    val state = combine(loader.state, unread.unreadCount) { content, unread -> stateOf().copy(content = content, unreadNotifications = unread) }
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), stateOf())

    private fun stateOf(): BusinessHomeState {
        val time = now()
        return BusinessHomeState(daypart = daypartAt(time.hour), weekday = time.dayOfWeek.ordinal, stage = merchant.stage.value)
    }

    fun onAction(action: BusinessHomeAction) {
        when (action) {
            BusinessHomeAction.OnRetry -> loader.load()
            BusinessHomeAction.OnRefresh -> loader.refresh()
            BusinessHomeAction.OnDemoStageClick -> merchant.showNextDemoStage()
            else -> Unit
        }
    }
}
