package com.khazena.khazena.feature.membership.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.toLoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.membership.domain.ActiveMembership
import com.khazena.khazena.feature.membership.domain.Invoice
import com.khazena.khazena.feature.membership.domain.MembershipPlan
import com.khazena.khazena.feature.membership.domain.MembershipRepository
import com.khazena.khazena.feature.membership.domain.PendingInvoice
import com.khazena.khazena.feature.membership.domain.SharedPlanInvite
import khazena.feature.membership.presentation.generated.resources.Res
import khazena.feature.membership.presentation.generated.resources.join_full
import khazena.feature.membership.presentation.generated.resources.join_not_found
import khazena.feature.membership.presentation.generated.resources.nothing_to_restore
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

sealed interface MembershipEvent {
    data object Activated : MembershipEvent
    data class OpenInvoice(val planId: String) : MembershipEvent
    data object InvoiceSubmitted : MembershipEvent
    data class ShowMessage(val message: UiText) : MembershipEvent
}

data class PlansState(
    val plans: LoadState<List<MembershipPlan>> = LoadState.Loading,
    val selectedId: String? = null,
    val termsAccepted: Boolean = false,
    val isBusy: Boolean = false,
) {
    val selected: MembershipPlan? get() = (plans as? LoadState.Data)?.value?.firstOrNull { it.id == selectedId }
    val canPay: Boolean get() = termsAccepted && selected != null && !isBusy
}

sealed interface PlansAction {
    data object OnRetry : PlansAction
    data object OnClose : PlansAction
    data object OnRestoreClick : PlansAction
    data class OnPlanClick(val id: String) : PlansAction
    data object OnInviteClick : PlansAction
    data class OnTermsChange(val accepted: Boolean) : PlansAction
    data object OnTermsLinkClick : PlansAction
    data object OnPayClick : PlansAction
    data object OnPayCashClick : PlansAction
}

class PlansViewModel(private val repository: MembershipRepository) : ViewModel() {
    private val _state = MutableStateFlow(PlansState())
    val state = _state.asStateFlow()

    private val events = Channel<MembershipEvent>()
    val eventFlow = events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        _state.update { it.copy(plans = LoadState.Loading) }
        viewModelScope.launch {
            val result = repository.getPlans()
            _state.update { state ->
                val plans = result.toLoadState { it.isEmpty() }
                val best = (plans as? LoadState.Data)?.value?.let { list -> list.firstOrNull { it.isBestValue } ?: list.first() }
                state.copy(plans = plans, selectedId = state.selectedId ?: best?.id)
            }
        }
    }

    fun onAction(action: PlansAction) {
        when (action) {
            PlansAction.OnRetry -> load()
            is PlansAction.OnPlanClick -> _state.update { it.copy(selectedId = action.id) }
            is PlansAction.OnTermsChange -> _state.update { it.copy(termsAccepted = action.accepted) }
            PlansAction.OnPayClick -> {
                val plan = _state.value.selected?.takeIf { _state.value.canPay } ?: return
                busy { repository.payWithFib(plan.id).send { MembershipEvent.Activated } }
            }
            PlansAction.OnPayCashClick -> {
                val plan = _state.value.selected?.takeIf { _state.value.canPay } ?: return
                viewModelScope.launch { events.send(MembershipEvent.OpenInvoice(plan.id)) }
            }
            PlansAction.OnRestoreClick -> busy {
                when (val result = repository.getMembership()) {
                    is Result.Success -> events.send(
                        if (result.data != null) MembershipEvent.Activated else MembershipEvent.ShowMessage(UiText.Resource(Res.string.nothing_to_restore)),
                    )
                    is Result.Error -> events.send(MembershipEvent.ShowMessage(result.error.toUiText()))
                }
            }
            PlansAction.OnClose, PlansAction.OnInviteClick, PlansAction.OnTermsLinkClick -> Unit
        }
    }

    private fun busy(block: suspend () -> Unit) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            block()
            _state.update { it.copy(isBusy = false) }
        }
    }

    private suspend fun <T> Result<T, DataError>.send(onSuccess: () -> MembershipEvent) = events.send(
        when (this) {
            is Result.Success -> onSuccess()
            is Result.Error -> MembershipEvent.ShowMessage(error.toUiText())
        },
    )
}

// Ids are read by key rather than toRoute(), which needs an Android Bundle and so breaks host tests.
class InvoiceViewModel(private val repository: MembershipRepository, savedStateHandle: SavedStateHandle) : ViewModel() {
    private val planId: String = checkNotNull(savedStateHandle[InvoiceRoute::planId.name])
    private val loader = ContentLoader(viewModelScope, isEmpty = { false }, onRefreshFailed = {}, fetch = { repository.createInvoice(planId) })
    val state: StateFlow<ContentState<Invoice>> = loader.state
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ContentState())

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val events = Channel<MembershipEvent>()
    val eventFlow = events.receiveAsFlow()

    fun retry() = loader.load()

    fun submit() {
        val invoice = (state.value.content as? LoadState.Data)?.value ?: return
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            events.send(
                when (val result = repository.submitInvoice(invoice.number)) {
                    is Result.Success -> MembershipEvent.InvoiceSubmitted
                    is Result.Error -> MembershipEvent.ShowMessage(result.error.toUiText())
                },
            )
            _isSubmitting.value = false
        }
    }
}

class CallToPayViewModel(repository: MembershipRepository) : ViewModel() {
    private val loader = ContentLoader(viewModelScope, isEmpty = { false }, onRefreshFailed = {}, fetch = repository::getPendingInvoice)
    val state: StateFlow<ContentState<PendingInvoice>> = loader.state
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ContentState())

    fun retry() = loader.load()
}

class ActivatedViewModel(repository: MembershipRepository) : ViewModel() {
    private val loader = ContentLoader(viewModelScope, isEmpty = { it == null }, onRefreshFailed = {}, fetch = repository::getMembership)
    val state: StateFlow<ContentState<ActiveMembership?>> = loader.state
        .onStart { loader.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ContentState())

    fun retry() = loader.load()
}

sealed interface InviteLookup {
    data object Idle : InviteLookup
    data object Checking : InviteLookup
    data class Found(val invite: SharedPlanInvite) : InviteLookup
    data class Failed(val message: UiText) : InviteLookup
}

data class JoinPlanState(val code: String = "", val lookup: InviteLookup = InviteLookup.Idle, val isJoining: Boolean = false)

class JoinPlanViewModel(private val repository: MembershipRepository) : ViewModel() {
    private val _state = MutableStateFlow(JoinPlanState())
    val state = _state.asStateFlow()

    private val events = Channel<MembershipEvent>()
    val eventFlow = events.receiveAsFlow()

    private var lookupJob: Job? = null

    fun onCodeChange(input: String) {
        // The field keeps exactly what was typed (rewriting it mid-composition drops letters); only the lookup is normalised.
        val text = input.take(MAX_CODE_LENGTH)
        val code = text.uppercase().filter { it.isLetterOrDigit() || it == '-' }
        if (text == _state.value.code) return
        lookupJob?.cancel()
        _state.update { it.copy(code = text, lookup = if (code.length >= MIN_CODE_LENGTH) InviteLookup.Checking else InviteLookup.Idle) }
        if (code.length < MIN_CODE_LENGTH) return
        lookupJob = viewModelScope.launch {
            delay(LOOKUP_DEBOUNCE)
            val lookup = when (val result = repository.findInvite(code)) {
                is Result.Success -> InviteLookup.Found(result.data)
                is Result.Error -> InviteLookup.Failed(
                    when (result.error) {
                        DataError.Network.NOT_FOUND -> UiText.Resource(Res.string.join_not_found)
                        DataError.Network.CONFLICT -> UiText.Resource(Res.string.join_full)
                        else -> result.error.toUiText()
                    },
                )
            }
            _state.update { it.copy(lookup = lookup) }
        }
    }

    fun join() {
        val invite = (_state.value.lookup as? InviteLookup.Found)?.invite ?: return
        if (_state.value.isJoining || invite.seatsLeft == 0) return
        _state.update { it.copy(isJoining = true) }
        viewModelScope.launch {
            events.send(
                when (val result = repository.joinSharedPlan(invite.code)) {
                    is Result.Success -> MembershipEvent.Activated
                    is Result.Error -> MembershipEvent.ShowMessage(result.error.toUiText())
                },
            )
            _state.update { it.copy(isJoining = false) }
        }
    }
}

private const val MIN_CODE_LENGTH = 8
private const val MAX_CODE_LENGTH = 16
private val LOOKUP_DEBOUNCE = 400.milliseconds
