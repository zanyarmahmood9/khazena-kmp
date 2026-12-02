package com.khazena.khazena.feature.business.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.notifications.UnreadNotifications
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.toLoadState
import com.khazena.khazena.feature.business.home.domain.BusinessHomeRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class BusinessHomeViewModel(
    repository: BusinessHomeRepository,
    private val merchant: MerchantRepository,
    private val cityRepository: CityRepository,
    unread: UnreadNotifications,
    private val now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val eventChannel = Channel<BusinessHomeEvent>()
    val events = eventChannel.receiveAsFlow()

    private val loader = ContentLoader(
        scope = viewModelScope,
        isEmpty = { false },
        onRefreshFailed = { eventChannel.send(BusinessHomeEvent.ShowMessage(it)) },
        fetch = repository::getHome,
    )

    init {
        // Approval (or the debug stage switch) changes the whole page.
        merchant.stage.drop(1).onEach { loader.load() }.launchIn(viewModelScope)
    }

    private val city = MutableStateFlow<LocalizedText?>(null)
    private val cities = MutableStateFlow<LoadState<List<CityChoice>>?>(null)

    val state = combine(loader.state, unread.unreadCount, city, cities) { content, unread, city, cities ->
        stateOf().copy(content = content, unreadNotifications = unread, city = city, cities = cities)
    }
        .onStart {
            loader.loadOnce()
            if (city.value == null) viewModelScope.launch { city.value = cityRepository.currentCity() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), stateOf())

    private fun stateOf(): BusinessHomeState {
        val time = now()
        return BusinessHomeState(daypart = daypartAt(time.hour), weekday = time.dayOfWeek.ordinal)
    }

    fun onAction(action: BusinessHomeAction) {
        when (action) {
            BusinessHomeAction.OnRetry -> loader.load()
            BusinessHomeAction.OnRefresh -> loader.refresh()
            BusinessHomeAction.OnDemoStageClick -> merchant.showNextDemoStage()
            BusinessHomeAction.OnCityClick -> {
                cities.value = LoadState.Loading
                viewModelScope.launch { cities.value = cityRepository.getCities().toLoadState { it.isEmpty() } }
            }
            is BusinessHomeAction.OnCityPick -> pickCity { cityRepository.selectCity(action.id) }
            BusinessHomeAction.OnUseLocationClick -> pickCity { cityRepository.selectCurrentLocationCity() }
            BusinessHomeAction.OnCitySheetDismiss -> cities.value = null
            else -> Unit
        }
    }

    private fun pickCity(select: suspend () -> Unit) {
        cities.value = null
        viewModelScope.launch {
            select()
            city.value = cityRepository.currentCity()
        }
    }
}
