package com.khazena.khazena.feature.business.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.profile.domain.ABOUT_MAX
import com.khazena.khazena.feature.business.profile.domain.StoreCategory
import com.khazena.khazena.feature.business.profile.domain.StoreDetails
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import com.khazena.khazena.feature.business.profile.domain.StoreRepository
import khazena.feature.business.profile.presentation.generated.resources.Res
import khazena.feature.business.profile.presentation.generated.resources.details_saved
import khazena.feature.business.profile.presentation.generated.resources.details_sent_for_review
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreDetailsState(
    val profile: StoreProfile? = null,
    val details: StoreDetails? = null,
    val isCategorySheetOpen: Boolean = false,
    val pickedCategory: StoreCategory? = null,
    val categoryQuery: String = "",
    val saving: Boolean = false,
) {
    val canSave get() = details != null && details != profile?.details && details.name.isNotBlank() && !saving
}

sealed interface StoreDetailsAction {
    data object OnBack : StoreDetailsAction
    data object OnPhotosClick : StoreDetailsAction
    data class OnChange(val details: StoreDetails) : StoreDetailsAction
    data object OnCategoryClick : StoreDetailsAction
    data class OnCategoryQuery(val query: String) : StoreDetailsAction
    data class OnPickCategory(val category: StoreCategory) : StoreDetailsAction
    data object OnChooseCategory : StoreDetailsAction
    data object OnSheetDismiss : StoreDetailsAction
    data object OnSaveClick : StoreDetailsAction
}

sealed interface StoreDetailsEvent {
    data class ShowMessage(val message: UiText) : StoreDetailsEvent
}

class StoreDetailsViewModel(private val repository: StoreRepository) : ViewModel() {

    private val _state = MutableStateFlow(StoreDetailsState())
    val state = _state.asStateFlow()

    private val eventChannel = Channel<StoreDetailsEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            load()
            // New photos are saved on the Photos screen, so pick them up when coming back.
            repository.changes.collect { load() }
        }
    }

    private suspend fun load() {
        when (val result = repository.getProfile()) {
            is Result.Success -> result.data?.let { p ->
                _state.update { it.copy(profile = p, details = if (it.details == it.profile?.details) p.details else it.details) }
            }
            is Result.Error -> eventChannel.send(StoreDetailsEvent.ShowMessage(result.error.toUiText()))
        }
    }

    fun onAction(action: StoreDetailsAction) {
        when (action) {
            is StoreDetailsAction.OnChange -> _state.update { it.copy(details = action.details.copy(about = action.details.about.take(ABOUT_MAX))) }
            StoreDetailsAction.OnCategoryClick -> _state.update { it.copy(isCategorySheetOpen = true, pickedCategory = it.details?.category, categoryQuery = "") }
            is StoreDetailsAction.OnCategoryQuery -> _state.update { it.copy(categoryQuery = action.query) }
            is StoreDetailsAction.OnPickCategory -> _state.update { it.copy(pickedCategory = action.category) }
            StoreDetailsAction.OnChooseCategory -> _state.update { s ->
                s.copy(isCategorySheetOpen = false, details = s.pickedCategory?.let { s.details?.copy(category = it) } ?: s.details)
            }
            StoreDetailsAction.OnSheetDismiss -> _state.update { it.copy(isCategorySheetOpen = false) }
            StoreDetailsAction.OnSaveClick -> save()
            else -> Unit
        }
    }

    private fun save() {
        val s = _state.value
        val details = s.details ?: return
        val original = s.profile?.details ?: return
        if (!s.canSave) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val trimmed = details.copy(name = details.name.trim(), about = details.about.trim())
            when (val result = repository.saveDetails(trimmed)) {
                is Result.Success -> {
                    val reviewed = trimmed.name != original.name || trimmed.category != original.category
                    _state.update { st -> st.copy(profile = st.profile?.copy(details = trimmed), details = trimmed) }
                    eventChannel.send(StoreDetailsEvent.ShowMessage(UiText.Resource(if (reviewed) Res.string.details_sent_for_review else Res.string.details_saved)))
                }
                is Result.Error -> eventChannel.send(StoreDetailsEvent.ShowMessage(result.error.toUiText()))
            }
            _state.update { it.copy(saving = false) }
        }
    }
}
