package com.khazena.khazena.feature.business.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.language.LanguageRepository
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.domain.session.SessionRepository
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.feature.business.profile.domain.StoreRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class StoreViewModel(
    repository: StoreRepository,
    private val languageRepository: LanguageRepository,
    private val notificationPreferences: NotificationPreferences,
    private val session: SessionRepository,
    private val now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val eventChannel = Channel<StoreEvent>()
    val events = eventChannel.receiveAsFlow()

    private val ui = MutableStateFlow(StoreState())

    private val loader = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it == null },
        onRefreshFailed = { eventChannel.send(StoreEvent.ShowMessage(it)) },
        fetch = repository::getProfile,
    )

    init {
        viewModelScope.launch { repository.changes.collect { loader.load() } }
    }

    val state = combine(ui, loader.state, languageRepository.language, notificationPreferences.enabled) { ui, content, language, notifications ->
        ui.copy(content = content, now = now(), language = language, pickedLanguage = ui.pickedLanguage ?: language, notificationsEnabled = notifications)
    }
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), StoreState())

    fun onAction(action: StoreAction) {
        when (action) {
            StoreAction.OnRetry -> loader.load()
            StoreAction.OnRefresh -> loader.refresh()
            StoreAction.OnLanguageClick -> ui.update { it.copy(isLanguageSheetOpen = true, pickedLanguage = null) }
            is StoreAction.OnPickLanguage -> ui.update { it.copy(pickedLanguage = action.language) }
            StoreAction.OnDismissLanguageSheet -> ui.update { it.copy(isLanguageSheetOpen = false, pickedLanguage = null) }
            StoreAction.OnApplyLanguage -> {
                val picked = state.value.pickedLanguage ?: return
                ui.update { it.copy(isLanguageSheetOpen = false, pickedLanguage = null) }
                viewModelScope.launch { languageRepository.setLanguage(picked) }
            }
            is StoreAction.OnNotificationsToggle -> viewModelScope.launch { notificationPreferences.setEnabled(action.enabled) }
            StoreAction.OnLogOutClick -> ui.update { it.copy(isLogOutSheetOpen = true) }
            StoreAction.OnLogOutDismiss -> ui.update { it.copy(isLogOutSheetOpen = false) }
            StoreAction.OnLogOutConfirm -> viewModelScope.launch {
                ui.update { it.copy(isLogOutSheetOpen = false) }
                session.signOut()
                eventChannel.send(StoreEvent.LoggedOut)
            }
            else -> Unit
        }
    }
}
