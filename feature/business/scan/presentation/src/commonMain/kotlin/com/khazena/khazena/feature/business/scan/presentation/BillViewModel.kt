package com.khazena.khazena.feature.business.scan.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.scan.domain.BillLine
import com.khazena.khazena.feature.business.scan.domain.ScanMemberRepository
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import com.khazena.khazena.feature.business.scan.domain.memberDiscount
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import com.khazena.khazena.feature.business.services.domain.ServicesRepository
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface BillFilter {
    data object All : BillFilter
    data object Popular : BillFilter
    data class Category(val id: String) : BillFilter
}

data class BillState(
    val member: ScannedMember? = null,
    val menu: ServiceMenu? = null,
    val picks: Map<String, Int> = emptyMap(),
    val typed: String = "",
    val query: String = "",
    val filter: BillFilter = BillFilter.All,
    val creating: Boolean = false,
) {
    val services: List<Service> = menu?.services.orEmpty().filter { it.isVisible }
    // B02d with a menu to pick from, B02c's keypad without one.
    val usesMenu: Boolean get() = services.isNotEmpty()
    val subtotal: Long get() = if (usesMenu) services.sumOf { it.priceIqd * (picks[it.id] ?: 0) } else typed.toLongOrNull() ?: 0
    val discount: Long get() = member?.let { memberDiscount(subtotal, it.discountPercent) } ?: 0
    val total: Long get() = subtotal - discount
    val pickedCount: Int get() = services.sumOf { picks[it.id] ?: 0 }
    val canCreate: Boolean get() = subtotal > 0 && !creating

    val filters: List<BillFilter>
        get() = buildList {
            add(BillFilter.All)
            if (services.any { it.isPopular }) add(BillFilter.Popular)
            menu?.categories.orEmpty().filter { category -> services.any { it.categoryId == category.id } }.forEach { add(BillFilter.Category(it.id)) }
        }

    fun shown(filter: BillFilter): List<Service> {
        val q = query.trim()
        return services
            .filter {
                when (filter) {
                    BillFilter.All -> true
                    BillFilter.Popular -> it.isPopular
                    is BillFilter.Category -> it.categoryId == filter.id
                }
            }
            .filter { q.isEmpty() || it.name.contains(q) || it.description.contains(q) }
    }
}

private fun LocalizedText.contains(query: String) = listOf(ckb, en, ar).any { it.contains(query, ignoreCase = true) }

sealed interface BillAction {
    data object OnBackClick : BillAction
    data class OnQueryChange(val query: String) : BillAction
    data class OnFilterSelect(val filter: BillFilter) : BillAction
    data class OnAdd(val serviceId: String) : BillAction
    data class OnRemove(val serviceId: String) : BillAction
    data class OnKey(val digits: String) : BillAction
    data object OnDeleteKey : BillAction
    data object OnNoMenuClick : BillAction
    data object OnCreateClick : BillAction
}

sealed interface BillEvent {
    data class OpenReceipt(val receiptId: String) : BillEvent
    data class ShowMessage(val message: UiText) : BillEvent
    data object Close : BillEvent
}

class BillViewModel(
    savedStateHandle: SavedStateHandle,
    private val scans: ScanMemberRepository,
    services: ServicesRepository,
) : ViewModel() {

    private val memberId: String = savedStateHandle[BillRoute::memberId.name] ?: ""

    private val eventChannel = Channel<BillEvent>()
    val events = eventChannel.receiveAsFlow()

    private val ui = MutableStateFlow(BillState(member = scans.member(memberId)))

    val state = combine(ui, services.menu) { state, menu -> state.copy(menu = menu) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ui.value)

    init {
        // The verified member lives in memory only; after process death there is no bill to resume.
        if (ui.value.member == null) viewModelScope.launch { eventChannel.send(BillEvent.Close) }
    }

    fun onAction(action: BillAction) {
        when (action) {
            is BillAction.OnQueryChange -> ui.update { it.copy(query = action.query) }
            is BillAction.OnFilterSelect -> ui.update { it.copy(filter = action.filter) }
            is BillAction.OnAdd -> ui.update { it.copy(picks = it.picks + (action.serviceId to (it.picks[action.serviceId] ?: 0) + 1)) }
            is BillAction.OnRemove -> ui.update {
                val left = (it.picks[action.serviceId] ?: 0) - 1
                it.copy(picks = if (left > 0) it.picks + (action.serviceId to left) else it.picks - action.serviceId)
            }
            is BillAction.OnKey -> ui.update { it.copy(typed = (it.typed + action.digits).trimStart('0').take(MAX_DIGITS)) }
            BillAction.OnDeleteKey -> ui.update { it.copy(typed = it.typed.dropLast(1)) }
            BillAction.OnCreateClick -> create()
            BillAction.OnBackClick, BillAction.OnNoMenuClick -> Unit
        }
    }

    private fun create() {
        val bill = state.value
        // state.value lags ui by one combine emission, so guard on ui to stop a double tap.
        if (!bill.canCreate || ui.value.creating) return
        val lines = if (bill.usesMenu) {
            bill.services.mapNotNull { service -> bill.picks[service.id]?.let { BillLine(service.name, it, service.priceIqd) } }
        } else {
            emptyList()
        }
        ui.update { it.copy(creating = true) }
        viewModelScope.launch {
            when (val result = scans.createReceipt(memberId, lines, bill.subtotal)) {
                is Result.Success -> eventChannel.send(BillEvent.OpenReceipt(result.data.id))
                is Result.Error -> {
                    ui.update { it.copy(creating = false) }
                    eventChannel.send(BillEvent.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }
}

private const val MAX_DIGITS = 9
