package com.khazena.khazena.feature.onboarding.presentation.intro

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.language.AppLanguage
import com.khazena.khazena.core.domain.language.LanguageRepository
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.toLoadState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private const val PAGE_KEY = "page"

private data class Sheets(
    val isLanguageOpen: Boolean = false,
    val pickedLanguage: AppLanguage? = null,
    val cities: LoadState<List<CityChoice>>? = null,
)

class IntroViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val languageRepository: LanguageRepository,
    private val cityRepository: CityRepository,
) : ViewModel() {

    private val eventChannel = Channel<IntroEvent>()
    val events = eventChannel.receiveAsFlow()

    private val sheets = MutableStateFlow(Sheets())

    val state = combine(savedStateHandle.getStateFlow(PAGE_KEY, 0), languageRepository.language, sheets) { page, language, sheets ->
        IntroState(
            page = page,
            language = language,
            pickedLanguage = sheets.pickedLanguage ?: language,
            isLanguageSheetOpen = sheets.isLanguageOpen,
            cities = sheets.cities,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), IntroState(page = savedStateHandle[PAGE_KEY] ?: 0))

    fun onAction(action: IntroAction) {
        when (action) {
            is IntroAction.OnPageSettled -> savedStateHandle[PAGE_KEY] = action.page
            IntroAction.OnNextClick -> {
                val page = state.value.page
                if (page >= INTRO_PAGE_COUNT - 1) openCities() else savedStateHandle[PAGE_KEY] = page + 1
            }
            IntroAction.OnBackClick -> savedStateHandle[PAGE_KEY] = (state.value.page - 1).coerceAtLeast(0)
            IntroAction.OnSkipClick -> openCities()
            // Granted: preselect the city we located so the sheet only asks the user to confirm it.
            is IntroAction.OnLocationAnswered -> viewModelScope.launch {
                if (action.granted) cityRepository.selectCurrentLocationCity()
                openCities()
            }
            IntroAction.OnLanguageClick -> sheets.update { it.copy(isLanguageOpen = true, pickedLanguage = null) }
            is IntroAction.OnPickLanguage -> sheets.update { it.copy(pickedLanguage = action.language) }
            IntroAction.OnDismissLanguageSheet -> sheets.update { it.copy(isLanguageOpen = false, pickedLanguage = null) }
            IntroAction.OnApplyLanguage -> {
                val picked = state.value.pickedLanguage ?: return
                sheets.update { it.copy(isLanguageOpen = false, pickedLanguage = null) }
                viewModelScope.launch { languageRepository.setLanguage(picked) }
            }
            is IntroAction.OnCityPick -> finish { cityRepository.selectCity(action.id) }
            is IntroAction.OnUseLocationAnswered ->
                if (action.granted) finish { cityRepository.selectCurrentLocationCity() } else openCities()
            IntroAction.OnCitySheetDismiss -> finish {}
        }
    }

    private fun openCities() {
        sheets.update { it.copy(cities = LoadState.Loading) }
        viewModelScope.launch {
            val cities = cityRepository.getCities().toLoadState { it.isEmpty() }
            // A sheet closed while loading stays closed.
            sheets.update { if (it.cities == LoadState.Loading) it.copy(cities = cities) else it }
        }
    }

    private fun finish(select: suspend () -> Unit) {
        sheets.update { it.copy(cities = null) }
        viewModelScope.launch {
            select()
            eventChannel.send(IntroEvent.Finished)
        }
    }
}
