package com.khazena.khazena.feature.business.scan.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.scan.domain.CodeCheck
import com.khazena.khazena.feature.business.scan.domain.MEMBER_CODE_LENGTH
import com.khazena.khazena.feature.business.scan.domain.ScanMemberRepository
import com.khazena.khazena.feature.business.scan.domain.normalizeMemberCode
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScanMemberViewModel(savedStateHandle: SavedStateHandle, private val repository: ScanMemberRepository) : ViewModel() {

    private val eventChannel = Channel<ScanMemberEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _state = MutableStateFlow(
        ScanMemberState(sheet = ScanSheet.EnterCode.takeIf { savedStateHandle[ScanMemberRoute::enterCode.name] ?: false }),
    )
    val state = _state.asStateFlow()

    // The camera reports the same code on every frame; a code already answered waits before it is checked again.
    private var lastCode: String? = null
    private var lastAnswered = TimeSource.Monotonic.markNow()

    fun onAction(action: ScanMemberAction) {
        when (action) {
            is ScanMemberAction.OnCodeScanned -> {
                val current = _state.value
                val sameAsLast = action.code == lastCode && lastAnswered.elapsedNow() < RescanPause
                if (current.sheet != null || current.phase != ScanPhase.Scanning || sameAsLast) return
                lastCode = action.code
                check(action.code)
            }
            ScanMemberAction.OnTorchClick -> _state.update { it.copy(torchOn = !it.torchOn) }
            ScanMemberAction.OnEnterCodeClick -> _state.update { it.copy(sheet = ScanSheet.EnterCode) }
            is ScanMemberAction.OnTypedCodeChange ->
                _state.update { it.copy(typedCode = normalizeMemberCode(action.code).take(MEMBER_CODE_LENGTH)) }
            ScanMemberAction.OnVerifyClick -> if (_state.value.canVerify) check(_state.value.typedCode)
            ScanMemberAction.OnSheetDismiss -> {
                lastAnswered = TimeSource.Monotonic.markNow()
                _state.update { it.copy(sheet = null) }
            }
            ScanMemberAction.OnCloseClick, ScanMemberAction.OnBackHomeClick -> Unit
        }
    }

    private fun check(code: String) {
        _state.update { it.copy(phase = ScanPhase.Checking) }
        viewModelScope.launch {
            when (val result = repository.check(code)) {
                is Result.Success -> answer(result.data)
                is Result.Error -> {
                    _state.update { it.copy(phase = ScanPhase.Scanning) }
                    eventChannel.send(ScanMemberEvent.ShowMessage(result.error.toUiText()))
                }
            }
            lastAnswered = TimeSource.Monotonic.markNow()
        }
    }

    private suspend fun answer(check: CodeCheck) {
        val sheet = when (check) {
            is CodeCheck.Verified -> {
                _state.update { it.copy(phase = ScanPhase.Verified) }
                // Lets the green viewfinder land before the bill slides in.
                delay(VerifiedBeat)
                eventChannel.send(ScanMemberEvent.OpenBill(check.member.id))
                delay(VerifiedBeat)
                _state.value = ScanMemberState()
                return
            }
            is CodeCheck.MembershipExpired -> ScanSheet.MembershipExpired(check.member, check.endedOn)
            CodeCheck.CodeExpired -> ScanSheet.CodeExpired
            CodeCheck.NotRecognised -> ScanSheet.NotRecognised
        }
        _state.update { it.copy(phase = ScanPhase.Scanning, sheet = sheet) }
    }
}

private val RescanPause = 3.seconds
private val VerifiedBeat = 450.milliseconds
