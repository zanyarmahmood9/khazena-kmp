package com.khazena.khazena.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.map
import com.khazena.khazena.core.domain.notifications.UnreadNotifications
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.state.toLoadState
import com.khazena.khazena.feature.home.domain.HomeRepository
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class HomeViewModel(
    repository: HomeRepository,
    private val cityRepository: CityRepository,
    unread: UnreadNotifications,
    private val hourOfDay: () -> Int = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour },
) : ViewModel() {

    private val eventChannel = Channel<HomeEvent>()
    val events = eventChannel.receiveAsFlow()

    private val feed = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it.isEmpty },
        onRefreshFailed = { eventChannel.send(HomeEvent.ShowMessage(it)) },
        fetch = repository::getHomeFeed,
    )

    private val cities = MutableStateFlow<LoadState<List<CityChoice>>?>(null)

    val state = combine(feed.state, unread.unreadCount, cities) { feed, unread, cities ->
        HomeState(feed = feed, daypart = daypartAt(hourOfDay()), unreadNotifications = unread, cities = cities)
    }
        .onStart { feed.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), HomeState(daypart = daypartAt(hourOfDay())))

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnRetry -> feed.load()
            HomeAction.OnRefresh -> feed.refresh()
            HomeAction.OnCityClick -> {
                cities.value = LoadState.Loading
                viewModelScope.launch {
                    // Nothing picked yet means the header is showing the default (first) city, so mark that one.
                    cities.value = cityRepository.getCities()
                        .map { list -> if (list.any { it.isSelected }) list else list.mapIndexed { i, city -> city.copy(isSelected = i == 0) } }
                        .toLoadState { it.isEmpty() }
                }
            }
            is HomeAction.OnCityPick -> pickCity { cityRepository.selectCity(action.id) }
            HomeAction.OnUseLocationClick -> pickCity { cityRepository.selectCurrentLocationCity() }
            HomeAction.OnCitySheetDismiss -> cities.value = null
            else -> Unit
        }
    }

    private fun pickCity(select: suspend () -> Unit) {
        cities.value = null
        viewModelScope.launch {
            select()
            feed.refresh()
        }
    }
}

