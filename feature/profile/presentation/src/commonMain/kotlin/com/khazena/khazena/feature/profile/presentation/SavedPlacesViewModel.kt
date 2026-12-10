package com.khazena.khazena.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.domain.saved.SavedPlaces
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.profile.domain.PlaceCategory
import com.khazena.khazena.feature.profile.domain.SavedPlace
import com.khazena.khazena.feature.profile.domain.SavedPlacesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

enum class SavedView { Grid, Map }

enum class SavedSort { Discount, Distance }

data class SavedPlacesState(
    val places: LoadState<List<SavedPlace>> = LoadState.Loading,
    val categoryId: String? = null,
    val sort: SavedSort = SavedSort.Discount,
    val view: SavedView = SavedView.Grid,
    val dealAlerts: Boolean = true,
    val selectedId: String? = null,
    /** The place just un-hearted, while its Undo toast shows (Figma 05h). */
    val removed: SavedPlace? = null,
) {
    private val all: List<SavedPlace> get() = (places as? LoadState.Data)?.value.orEmpty()

    /** Category chips with their counts; only categories that still have a place. */
    val categories: List<Pair<PlaceCategory, Int>> get() = all.groupBy { it.category }.map { (category, list) -> category to list.size }

    val shown: List<SavedPlace>
        get() = all.filter { categoryId == null || it.category.id == categoryId }
            .let { list -> if (sort == SavedSort.Discount) list.sortedByDescending { it.discountPercent } else list.sortedBy { it.distanceKm } }

    val total: Int get() = all.size
    val selected: SavedPlace? get() = shown.firstOrNull { it.id == selectedId } ?: shown.firstOrNull()
}

sealed interface SavedPlacesAction {
    data object OnBack : SavedPlacesAction
    data object OnRetry : SavedPlacesAction
    data class OnViewSelect(val view: SavedView) : SavedPlacesAction
    data class OnCategoryClick(val id: String?) : SavedPlacesAction
    data object OnSortClick : SavedPlacesAction
    data class OnDealAlertsChange(val enabled: Boolean) : SavedPlacesAction
    data class OnUnsaveClick(val id: String) : SavedPlacesAction
    data object OnUndoClick : SavedPlacesAction
    data class OnPlaceClick(val id: String) : SavedPlacesAction
    data class OnPinClick(val id: String) : SavedPlacesAction
    data class OnDirectionsClick(val place: SavedPlace) : SavedPlacesAction
    data object OnExploreClick : SavedPlacesAction
}

class SavedPlacesViewModel(
    private val repository: SavedPlacesRepository,
    private val savedPlaces: SavedPlaces,
    private val notifications: NotificationPreferences,
) : ViewModel() {

    private val ui = MutableStateFlow(SavedPlacesState())
    private val loaded = MutableStateFlow<LoadState<List<SavedPlace>>>(LoadState.Loading)
    private var undoJob: Job? = null

    // Places drop out as soon as they're un-hearted here or on a store page, and come back on Undo.
    val state = combine(ui, loaded, savedPlaces.ids, notifications.enabled) { ui, loaded, ids, alerts ->
        val places = when (loaded) {
            is LoadState.Data -> loaded.value.filter { it.id in ids }.let { if (it.isEmpty()) LoadState.Empty else LoadState.Data(it) }
            else -> loaded
        }
        ui.copy(places = places, dealAlerts = alerts, categoryId = ui.categoryId?.takeIf { id -> (places as? LoadState.Data)?.value?.any { it.category.id == id } == true })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), SavedPlacesState())

    init {
        load()
        // A place hearted elsewhere while this screen lives needs its details fetched.
        savedPlaces.ids.onEach { ids ->
            val known = (loaded.value as? LoadState.Data)?.value?.map { it.id }?.toSet() ?: return@onEach
            if (!known.containsAll(ids)) load(silent = true)
        }.launchIn(viewModelScope)
    }

    private fun load(silent: Boolean = false) {
        if (!silent) loaded.value = LoadState.Loading
        viewModelScope.launch {
            loaded.value = when (val result = repository.getPlaces(savedPlaces.ids.value)) {
                is Result.Success -> LoadState.Data(result.data)
                is Result.Error -> if (silent && loaded.value is LoadState.Data) loaded.value else LoadState.Error(result.error.toUiText())
            }
        }
    }

    fun onAction(action: SavedPlacesAction) {
        when (action) {
            SavedPlacesAction.OnRetry -> load()
            is SavedPlacesAction.OnViewSelect -> ui.update { it.copy(view = action.view) }
            is SavedPlacesAction.OnCategoryClick -> ui.update { it.copy(categoryId = action.id, selectedId = null) }
            SavedPlacesAction.OnSortClick -> ui.update { it.copy(sort = if (it.sort == SavedSort.Discount) SavedSort.Distance else SavedSort.Discount) }
            is SavedPlacesAction.OnDealAlertsChange -> viewModelScope.launch { notifications.setEnabled(action.enabled) }
            is SavedPlacesAction.OnPinClick -> ui.update { it.copy(selectedId = action.id) }
            is SavedPlacesAction.OnUnsaveClick -> {
                val place = state.value.shown.firstOrNull { it.id == action.id } ?: return
                savedPlaces.setSaved(place.id, false)
                ui.update { it.copy(removed = place) }
                undoJob?.cancel()
                undoJob = viewModelScope.launch {
                    delay(UNDO_WINDOW)
                    ui.update { it.copy(removed = null) }
                }
            }
            SavedPlacesAction.OnUndoClick -> {
                val place = ui.value.removed ?: return
                undoJob?.cancel()
                savedPlaces.setSaved(place.id, true)
                ui.update { it.copy(removed = null) }
            }
            else -> Unit
        }
    }
}

private val UNDO_WINDOW = 4.seconds
