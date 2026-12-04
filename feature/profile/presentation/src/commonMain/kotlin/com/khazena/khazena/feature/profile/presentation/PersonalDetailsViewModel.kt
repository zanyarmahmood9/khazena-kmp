package com.khazena.khazena.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.profile.domain.Gender
import com.khazena.khazena.feature.profile.domain.PersonalDetails
import com.khazena.khazena.feature.profile.domain.ProfileRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersonalDetailsState(
    val saved: LoadState<PersonalDetails> = LoadState.Loading,
    val fullName: String = "",
    val gender: Gender? = null,
    val city: LocalizedText? = null,
    val cities: List<LocalizedText> = emptyList(),
    val isSaving: Boolean = false,
) {
    private val original get() = (saved as? LoadState.Data)?.value
    val canSave: Boolean
        get() = !isSaving && fullName.isNotBlank() && original?.let { it.fullName != fullName.trim() || it.gender != gender || it.city != city } == true
}

sealed interface PersonalDetailsAction {
    data object OnBack : PersonalDetailsAction
    data object OnRetry : PersonalDetailsAction
    data class OnNameChange(val name: String) : PersonalDetailsAction
    data class OnGenderPick(val gender: Gender) : PersonalDetailsAction
    data class OnCityPick(val city: LocalizedText) : PersonalDetailsAction
    data object OnChangePhotoClick : PersonalDetailsAction
    data object OnSaveClick : PersonalDetailsAction
}

sealed interface PersonalDetailsEvent {
    data object Saved : PersonalDetailsEvent
    data class ShowMessage(val message: UiText) : PersonalDetailsEvent
}

class PersonalDetailsViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _state = MutableStateFlow(PersonalDetailsState(cities = repository.cities))
    val state = _state.asStateFlow()

    private val events = Channel<PersonalDetailsEvent>()
    val eventFlow = events.receiveAsFlow()

    init {
        load()
    }

    private fun load() {
        _state.update { it.copy(saved = LoadState.Loading) }
        viewModelScope.launch {
            when (val result = repository.getProfile()) {
                is Result.Success -> {
                    val details = result.data?.details
                    _state.update {
                        if (details == null) it.copy(saved = LoadState.Empty)
                        else it.copy(saved = LoadState.Data(details), fullName = details.fullName, gender = details.gender, city = details.city)
                    }
                }
                is Result.Error -> _state.update { it.copy(saved = LoadState.Error(result.error.toUiText())) }
            }
        }
    }

    fun onAction(action: PersonalDetailsAction) {
        when (action) {
            PersonalDetailsAction.OnRetry -> load()
            is PersonalDetailsAction.OnNameChange -> _state.update { it.copy(fullName = action.name) }
            is PersonalDetailsAction.OnGenderPick -> _state.update { it.copy(gender = action.gender) }
            is PersonalDetailsAction.OnCityPick -> _state.update { it.copy(city = action.city) }
            PersonalDetailsAction.OnSaveClick -> save()
            PersonalDetailsAction.OnBack, PersonalDetailsAction.OnChangePhotoClick -> Unit
        }
    }

    private fun save() {
        val current = _state.value
        val original = (current.saved as? LoadState.Data)?.value ?: return
        if (!current.canSave) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val updated = original.copy(fullName = current.fullName.trim(), gender = current.gender, city = current.city ?: original.city)
            when (val result = repository.updateDetails(updated)) {
                is Result.Success -> {
                    _state.update { it.copy(isSaving = false, saved = LoadState.Data(updated), fullName = updated.fullName) }
                    events.send(PersonalDetailsEvent.Saved)
                }
                is Result.Error -> {
                    _state.update { it.copy(isSaving = false) }
                    events.send(PersonalDetailsEvent.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }
}
