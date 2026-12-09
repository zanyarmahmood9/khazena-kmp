package com.khazena.khazena.feature.business.services.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.business.services.domain.ServicesRepository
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

class ServicesViewModel(private val repository: ServicesRepository) : ViewModel() {

    private val eventChannel = Channel<ServicesEvent>()
    val events = eventChannel.receiveAsFlow()

    private val loader = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it.services.isEmpty() },
        onRefreshFailed = { eventChannel.send(ServicesEvent.ShowMessage(it)) },
        fetch = repository::getMenu,
    )

    private val ui = MutableStateFlow(ServicesState())

    // Once loaded, edits saved anywhere (editor, categories, the row switch) show here straight away.
    val state = combine(loader.state, repository.menu, ui) { loaded, live, ui ->
        val settled = loaded.content is LoadState.Data || loaded.content is LoadState.Empty
        ui.copy(
            content = if (settled) loaded.copy(content = if (live.services.isEmpty()) LoadState.Empty else LoadState.Data(live)) else loaded,
            menu = live.takeIf { settled },
        )
    }
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ServicesState())

    fun onAction(action: ServicesAction) {
        when (action) {
            ServicesAction.OnRetry -> loader.load()
            ServicesAction.OnRefresh -> loader.refresh()
            is ServicesAction.OnQueryChange -> ui.update { it.copy(query = action.query) }
            is ServicesAction.OnFilterSelect -> ui.update { it.copy(filter = action.filter) }
            is ServicesAction.OnVisibleChange -> viewModelScope.launch { repository.setVisible(action.serviceId, action.visible) }
            else -> Unit
        }
    }
}
