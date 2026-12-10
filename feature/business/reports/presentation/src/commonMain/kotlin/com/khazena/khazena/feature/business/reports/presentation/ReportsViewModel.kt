package com.khazena.khazena.feature.business.reports.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.reports.domain.ReportPeriod
import com.khazena.khazena.feature.business.reports.domain.ReportsRepository
import khazena.core.presentation.generated.resources.Res
import khazena.core.presentation.generated.resources.coming_soon
import khazena.core.presentation.generated.resources.refresh_failed
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

class ReportsViewModel(
    private val repository: ReportsRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val eventChannel = Channel<ReportsEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _state = MutableStateFlow(ReportsState(today()))
    private var started = false
    private var job: Job? = null

    val state = _state
        .onStart {
            if (!started) {
                started = true
                load(Load.Full)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), _state.value)

    fun onAction(action: ReportsAction) {
        when (action) {
            ReportsAction.OnRetry -> load(Load.Full)
            ReportsAction.OnRefresh -> load(if (_state.value.content.content is LoadState.Data) Load.Refresh else Load.Full)
            is ReportsAction.OnPeriodSelect -> if (action.period != _state.value.period) switchTo { it.copy(period = action.period) }
            ReportsAction.OnCustomClick -> _state.update { it.copy(isPickingDates = true) }
            ReportsAction.OnCustomDismiss -> _state.update { it.copy(isPickingDates = false) }
            is ReportsAction.OnKpiClick -> _state.update { it.copy(openKpi = action.kpi) }
            ReportsAction.OnKpiDismiss -> _state.update { it.copy(openKpi = null) }
            is ReportsAction.OnServiceClick -> _state.update { it.copy(openServiceId = action.id) }
            ReportsAction.OnServiceDismiss -> _state.update { it.copy(openServiceId = null) }
            is ReportsAction.OnCustomApply -> switchTo { it.copy(period = ReportPeriod.Custom, customRange = action.range, isPickingDates = false) }
            ReportsAction.OnExportClick -> viewModelScope.launch { eventChannel.send(ReportsEvent.ShowMessage(UiText.Resource(Res.string.coming_soon))) }
            ReportsAction.OnSeeAllReviewsClick, is ReportsAction.OnPriceReportClick, ReportsAction.OnScanMemberClick -> Unit
            is ReportsAction.OnEditServiceClick -> _state.update { it.copy(openServiceId = null) }
        }
    }

    private fun switchTo(change: (ReportsState) -> ReportsState) {
        _state.update(change)
        load(if (_state.value.content.content is LoadState.Data) Load.Switch else Load.Full)
    }

    private enum class Load { Full, Refresh, Switch }

    // A full load shows the skeleton; a refresh or a period switch keeps the last numbers on screen until the new ones land.
    private fun load(mode: Load) {
        job?.cancel()
        val shown = _state.value.content.content
        // The tab outlives midnight, so every load re-reads the date.
        _state.update {
            when (mode) {
                Load.Full -> it.copy(content = ContentState(LoadState.Loading), isSwitching = false)
                Load.Refresh -> it.copy(content = it.content.copy(isRefreshing = true))
                Load.Switch -> it.copy(isSwitching = true)
            }.copy(today = today())
        }
        job = viewModelScope.launch {
            when (val result = repository.getReport(_state.value.query)) {
                is Result.Success -> _state.update {
                    val report = result.data.report
                    it.copy(
                        storeName = result.data.storeName,
                        content = ContentState(if (report == null) LoadState.Empty else LoadState.Data(report)),
                        isSwitching = false,
                    )
                }
                is Result.Error -> if (mode == Load.Full) {
                    _state.update { it.copy(content = ContentState(LoadState.Error(result.error.toUiText())), isSwitching = false) }
                } else {
                    // Put the period back to the one whose numbers are still showing.
                    val showing = (shown as? LoadState.Data)?.value?.query
                    _state.update {
                        it.copy(
                            period = showing?.period ?: it.period,
                            customRange = if (showing?.period == ReportPeriod.Custom) showing.range else it.customRange,
                            content = it.content.copy(isRefreshing = false),
                            isSwitching = false,
                        )
                    }
                    eventChannel.send(ReportsEvent.ShowMessage(UiText.Resource(Res.string.refresh_failed)))
                }
            }
        }
    }
}
