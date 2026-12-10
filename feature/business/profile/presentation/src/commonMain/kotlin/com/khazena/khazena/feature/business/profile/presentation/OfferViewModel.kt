package com.khazena.khazena.feature.business.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.profile.domain.FIXED_STEP_IQD
import com.khazena.khazena.feature.business.profile.domain.OfferKind
import com.khazena.khazena.feature.business.profile.domain.PERCENT_MAX
import com.khazena.khazena.feature.business.profile.domain.PERCENT_MIN
import com.khazena.khazena.feature.business.profile.domain.StoreOffer
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import com.khazena.khazena.feature.business.profile.domain.StoreRepository
import com.khazena.khazena.feature.business.profile.domain.minimumBillFor
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import com.khazena.khazena.feature.business.services.domain.ServicesRepository
import khazena.feature.business.profile.presentation.generated.resources.Res
import khazena.feature.business.profile.presentation.generated.resources.offer_submitted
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

val PercentPresets = listOf(10, 15, 20, 25, 30, 40, 50)
val FixedPresets = listOf(2_000, 5_000, 10_000, 15_000)
const val EXAMPLE_BILL_IQD = 30_000L
private const val FIXED_MAX_IQD = 500_000
private const val PICKER_PREVIEW = 5

data class OfferState(
    val profile: StoreProfile? = null,
    val menu: ServiceMenu? = null,
    val kind: OfferKind = OfferKind.Percent,
    val percent: Int = 30,
    val fixedIqd: Int = 5_000,
    val selectedOnly: Boolean = false,
    val serviceIds: Set<String> = emptySet(),
    val query: String = "",
    val categoryId: String? = null,
    val showAll: Boolean = false,
    val customSheet: OfferKind? = null,
    val typed: String = "",
    val saving: Boolean = false,
) {
    val value get() = if (kind == OfferKind.Percent) percent else fixedIqd

    val offer get() = StoreOffer(
        kind = kind,
        value = value,
        serviceIds = serviceIds.takeIf { selectedOnly },
        minimumBillIqd = if (kind == OfferKind.Fixed) minimumBillFor(fixedIqd) else null,
    )

    val isLive get() = profile?.offer == offer

    val canSubmit get() = profile != null && !isLive && offer != profile.pendingOffer && (!selectedOnly || serviceIds.isNotEmpty()) && !saving

    val services: List<Service> get() = menu?.services.orEmpty()

    /** Rows under the picker's search and category filter, cut to five until "Show all". */
    val pickerRows: List<Service>
        get() {
            val q = query.trim()
            val rows = services.filter { (categoryId == null || it.categoryId == categoryId) && (q.isEmpty() || it.name.contains(q)) }
            return if (showAll || q.isNotEmpty()) rows else rows.take(PICKER_PREVIEW)
        }

    val hiddenCount get() = if (showAll || query.isNotBlank()) 0 else services.count { categoryId == null || it.categoryId == categoryId } - pickerRows.size

    val typedValue get() = typed.toIntOrNull() ?: 0

    val canSetCustom get() = when (customSheet) {
        OfferKind.Percent -> typedValue in PERCENT_MIN..PERCENT_MAX
        OfferKind.Fixed -> typedValue in FIXED_STEP_IQD..FIXED_MAX_IQD && typedValue % FIXED_STEP_IQD == 0
        null -> false
    }
}

private fun LocalizedText.contains(q: String) = listOf(ckb, en, ar).any { it.contains(q, ignoreCase = true) }

sealed interface OfferAction {
    data object OnBack : OfferAction
    data class OnKindChange(val kind: OfferKind) : OfferAction
    data class OnPresetClick(val value: Int) : OfferAction
    data object OnCustomClick : OfferAction
    data class OnAppliesToChange(val selectedOnly: Boolean) : OfferAction
    data class OnServiceToggle(val id: String) : OfferAction
    data object OnSelectAllClick : OfferAction
    data class OnQueryChange(val query: String) : OfferAction
    data class OnCategoryFilter(val categoryId: String?) : OfferAction
    data object OnShowAllClick : OfferAction
    data object OnRuleClick : OfferAction
    data class OnKey(val digits: String) : OfferAction
    data object OnDeleteKey : OfferAction
    data class OnStep(val up: Boolean) : OfferAction
    data class OnSlide(val value: Int) : OfferAction
    data object OnSetCustom : OfferAction
    data object OnSheetDismiss : OfferAction
    data object OnSubmitClick : OfferAction
}

class OfferViewModel(private val repository: StoreRepository, services: ServicesRepository) : ViewModel() {

    private val ui = MutableStateFlow(OfferState())
    private val messages = Channel<UiText>()
    val events = messages.receiveAsFlow()

    val state = combine(ui, services.menu) { s, menu -> s.copy(menu = menu) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), OfferState())

    init {
        viewModelScope.launch {
            when (val result = repository.getProfile()) {
                is Result.Success -> result.data?.let { p ->
                    // Start from the offer waiting for review, if any, so a second visit shows what was sent.
                    val o = p.pendingOffer ?: p.offer
                    ui.update {
                        it.copy(
                            profile = p,
                            kind = o.kind,
                            percent = if (o.kind == OfferKind.Percent) o.value else it.percent,
                            fixedIqd = if (o.kind == OfferKind.Fixed) o.value else it.fixedIqd,
                            selectedOnly = o.serviceIds != null,
                            serviceIds = o.serviceIds.orEmpty(),
                        )
                    }
                }
                is Result.Error -> messages.send(result.error.toUiText())
            }
        }
    }

    fun onAction(action: OfferAction) {
        when (action) {
            is OfferAction.OnKindChange -> ui.update { it.copy(kind = action.kind) }
            is OfferAction.OnPresetClick -> ui.update { if (it.kind == OfferKind.Percent) it.copy(percent = action.value) else it.copy(fixedIqd = action.value) }
            OfferAction.OnCustomClick -> ui.update { it.copy(customSheet = it.kind, typed = it.value.toString()) }
            is OfferAction.OnAppliesToChange -> ui.update { it.copy(selectedOnly = action.selectedOnly) }
            is OfferAction.OnServiceToggle -> ui.update { it.copy(serviceIds = if (action.id in it.serviceIds) it.serviceIds - action.id else it.serviceIds + action.id) }
            OfferAction.OnSelectAllClick -> ui.update { s ->
                val all = state.value.services.map { it.id }.toSet()
                s.copy(serviceIds = if (s.serviceIds.containsAll(all)) emptySet() else all)
            }
            is OfferAction.OnQueryChange -> ui.update { it.copy(query = action.query) }
            is OfferAction.OnCategoryFilter -> ui.update { it.copy(categoryId = action.categoryId) }
            OfferAction.OnShowAllClick -> ui.update { it.copy(showAll = true) }
            is OfferAction.OnKey -> ui.update {
                val max = if (it.customSheet == OfferKind.Percent) 2 else 6
                it.copy(typed = (it.typed + action.digits).trimStart('0').take(max))
            }
            OfferAction.OnDeleteKey -> ui.update { it.copy(typed = it.typed.dropLast(1)) }
            is OfferAction.OnStep -> ui.update {
                val next = if (it.customSheet == OfferKind.Percent) {
                    (it.typedValue + if (action.up) 1 else -1).coerceIn(PERCENT_MIN, PERCENT_MAX)
                } else {
                    val snapped = it.typedValue / FIXED_STEP_IQD * FIXED_STEP_IQD
                    (snapped + if (action.up) FIXED_STEP_IQD else if (snapped == it.typedValue) -FIXED_STEP_IQD else 0).coerceIn(FIXED_STEP_IQD, FIXED_MAX_IQD)
                }
                it.copy(typed = next.toString())
            }
            is OfferAction.OnSlide -> ui.update { it.copy(typed = action.value.coerceIn(PERCENT_MIN, PERCENT_MAX).toString()) }
            OfferAction.OnSetCustom -> ui.update { s ->
                if (!s.canSetCustom) return@update s
                if (s.customSheet == OfferKind.Percent) s.copy(percent = s.typedValue, customSheet = null) else s.copy(fixedIqd = s.typedValue, customSheet = null)
            }
            OfferAction.OnSheetDismiss -> ui.update { it.copy(customSheet = null) }
            OfferAction.OnSubmitClick -> submit()
            else -> Unit
        }
    }

    private fun submit() {
        val s = state.value
        if (!s.canSubmit || ui.value.saving) return
        ui.update { it.copy(saving = true) }
        viewModelScope.launch {
            when (val result = repository.submitOffer(s.offer)) {
                is Result.Success -> {
                    ui.update { it.copy(profile = it.profile?.copy(pendingOffer = s.offer)) }
                    messages.send(UiText.Resource(Res.string.offer_submitted))
                }
                is Result.Error -> messages.send(result.error.toUiText())
            }
            ui.update { it.copy(saving = false) }
        }
    }
}
