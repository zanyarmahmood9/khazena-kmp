package com.khazena.khazena.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.session.SessionRepository
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.profile.domain.ProfileRepository
import com.khazena.khazena.feature.profile.domain.UserProfile
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class DeleteAccountState(
    val profile: LoadState<UserProfile> = LoadState.Loading,
    val today: LocalDate = LocalDate(1970, 1, 1),
    val confirmed: Boolean = false,
    val isBusinessWarningOpen: Boolean = false,
    val isDeleting: Boolean = false,
)

sealed interface DeleteAccountAction {
    data object OnBack : DeleteAccountAction
    data object OnRetry : DeleteAccountAction
    data class OnConfirmChange(val confirmed: Boolean) : DeleteAccountAction
    data object OnDeleteClick : DeleteAccountAction
    data object OnConfirmDeleteBoth : DeleteAccountAction
    data object OnDismissBusinessWarning : DeleteAccountAction
    data object OnTransferClick : DeleteAccountAction
    data object OnLogOutInsteadClick : DeleteAccountAction
}

sealed interface DeleteAccountEvent {
    data class Deleted(val firstName: String) : DeleteAccountEvent
    data object LoggedOut : DeleteAccountEvent
    data class ShowMessage(val message: UiText) : DeleteAccountEvent
}

class DeleteAccountViewModel(
    private val repository: ProfileRepository,
    private val session: SessionRepository,
    today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val _state = MutableStateFlow(DeleteAccountState(today = today()))
    val state = _state.asStateFlow()

    private val events = Channel<DeleteAccountEvent>()
    val eventFlow = events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        _state.update { it.copy(profile = LoadState.Loading) }
        viewModelScope.launch {
            val loaded = when (val result = repository.getProfile()) {
                is Result.Success -> result.data?.let { LoadState.Data(it) } ?: LoadState.Empty
                is Result.Error -> LoadState.Error(result.error.toUiText())
            }
            _state.update { it.copy(profile = loaded) }
        }
    }

    fun onAction(action: DeleteAccountAction) {
        when (action) {
            DeleteAccountAction.OnRetry -> load()
            is DeleteAccountAction.OnConfirmChange -> _state.update { it.copy(confirmed = action.confirmed) }
            DeleteAccountAction.OnDeleteClick -> {
                val profile = (_state.value.profile as? LoadState.Data)?.value ?: return
                if (!_state.value.confirmed || _state.value.isDeleting) return
                // A linked business goes too, so it gets its own warning first (Figma 05j·B).
                if (profile.linkedBusiness != null) _state.update { it.copy(isBusinessWarningOpen = true) } else delete(profile)
            }
            DeleteAccountAction.OnConfirmDeleteBoth -> {
                val profile = (_state.value.profile as? LoadState.Data)?.value ?: return
                _state.update { it.copy(isBusinessWarningOpen = false) }
                delete(profile)
            }
            DeleteAccountAction.OnDismissBusinessWarning -> _state.update { it.copy(isBusinessWarningOpen = false) }
            DeleteAccountAction.OnLogOutInsteadClick -> viewModelScope.launch {
                session.signOut()
                events.send(DeleteAccountEvent.LoggedOut)
            }
            DeleteAccountAction.OnBack, DeleteAccountAction.OnTransferClick -> Unit
        }
    }

    private fun delete(profile: UserProfile) {
        _state.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            when (val result = repository.deleteAccount()) {
                is Result.Success -> events.send(DeleteAccountEvent.Deleted(profile.firstName))
                is Result.Error -> {
                    _state.update { it.copy(isDeleting = false) }
                    events.send(DeleteAccountEvent.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }
}
