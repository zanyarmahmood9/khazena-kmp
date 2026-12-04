package com.khazena.khazena.feature.scanme.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.scanme.domain.ConfirmedVisit
import com.khazena.khazena.feature.scanme.domain.MemberCode
import com.khazena.khazena.feature.scanme.domain.MerchantScan
import com.khazena.khazena.feature.scanme.domain.ScanMeRepository
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

private val RetryAfter = 5.seconds

class ScanMeViewModel(
    private val repository: ScanMeRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val code = MutableStateFlow<MemberCode?>(null)
    private val generating = MutableStateFlow(false)
    private val scan = MutableStateFlow<MerchantScan?>(null)
    private val confirmed = MutableStateFlow<ConfirmedVisit?>(null)
    private val visitSheetOpen = MutableStateFlow(false)

    private val membership = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = {},
        fetch = repository::getMembership,
    )

    val state = combine(
        combine(membership.state, code, generating, ::Triple),
        scan,
        confirmed,
        visitSheetOpen,
    ) { (membership, code, generating), scan, confirmed, sheetOpen ->
        val daysLeft = (membership.content as? LoadState.Data)?.value?.daysLeft(today()) ?: 0
        ScanMeState(membership, daysLeft, code, generating, scan, confirmed, sheetOpen)
    }
        .onStart { membership.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ScanMeState())

    init {
        // Only an active membership gets a live code; it rotates until a merchant scans it.
        viewModelScope.launch {
            membership.state
                .map { (it.content as? LoadState.Data)?.value?.takeIf { m -> m.daysLeft(today()) >= 0 } }
                .distinctUntilChanged()
                .collectLatest { active ->
                    if (active == null) return@collectLatest
                    coroutineScope {
                        val rotation = launch { rotateCodes() }
                        val scanned = repository.scans.first()
                        rotation.cancel()
                        generating.value = false
                        scan.value = scanned
                        confirmed.value = repository.confirmations.first()
                        visitSheetOpen.value = true
                    }
                }
        }
    }

    fun onAction(action: ScanMeAction) {
        when (action) {
            ScanMeAction.OnRetry -> membership.load()
            is ScanMeAction.OnReviewVisitClick, ScanMeAction.OnVisitSheetDismiss -> visitSheetOpen.value = false
            ScanMeAction.OnBackClick, ScanMeAction.OnRenewClick -> Unit
        }
    }

    private suspend fun rotateCodes() {
        while (true) {
            generating.value = true
            val next = repository.getMemberCode()
            generating.value = false
            when (next) {
                is Result.Success -> {
                    code.value = next.data
                    delay(next.data.validFor)
                }
                // The old code stays up (dimmed by the next attempt) rather than leaving an empty card.
                is Result.Error -> delay(RetryAfter)
            }
        }
    }
}
