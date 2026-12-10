package com.khazena.khazena.feature.notifications.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.notifications.domain.NotificationFilter
import com.khazena.khazena.feature.notifications.domain.NotificationsRepository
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
import kotlin.time.Duration.Companion.seconds

class NotificationsViewModel(
    private val repository: NotificationsRepository,
    preferences: NotificationPreferences,
) : ViewModel() {

    private val messages = Channel<UiText>()
    val events = messages.receiveAsFlow()

    private val feed = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it.items.isEmpty() },
        onRefreshFailed = { messages.send(it) },
        fetch = repository::getFeed,
    )

    private val filter = MutableStateFlow(NotificationFilter.All)

    // Read locally right away, so the dots clear without reloading the list.
    private val readHere = MutableStateFlow(emptySet<String>())

    val state = combine(feed.state, filter, readHere, preferences.enabled) { content, filter, read, enabled ->
        val shown = content.content
        val withRead = if (shown is LoadState.Data && read.isNotEmpty()) {
            content.copy(content = LoadState.Data(shown.value.copy(items = shown.value.items.map { if (it.id in read) it.copy(unread = false) else it })))
        } else {
            content
        }
        NotificationsState(withRead, filter, enabled)
    }
        .onStart { feed.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), NotificationsState())

    fun onAction(action: NotificationsAction) {
        when (action) {
            NotificationsAction.OnRetry -> feed.load()
            NotificationsAction.OnRefresh -> {
                readHere.value = emptySet()
                feed.refresh()
            }
            is NotificationsAction.OnFilterClick -> filter.value = action.filter
            NotificationsAction.OnMarkAllRead -> {
                val ids = (state.value.content.content as? LoadState.Data)?.value?.items?.map { it.id }.orEmpty()
                readHere.update { it + ids }
                viewModelScope.launch { repository.markAllRead() }
            }
            is NotificationsAction.OnNotificationClick -> {
                readHere.update { it + action.id }
                viewModelScope.launch { repository.markRead(action.id) }
            }
            NotificationsAction.OnBack, NotificationsAction.OnExploreClick -> Unit
        }
    }
}
