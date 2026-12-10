package com.khazena.khazena.feature.business.services.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.onFailure
import com.khazena.khazena.core.domain.onSuccess
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import com.khazena.khazena.feature.business.services.domain.ServicesRepository
import kotlin.random.Random
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.khazena.khazena.core.presentation.system.PhotoSource
import com.khazena.khazena.core.presentation.system.deletePhotoFiles
import com.khazena.khazena.feature.business.services.domain.MAX_SERVICE_PHOTOS

enum class EditorSheet { Category, NewCategory, Delete, AddPhoto }

data class ServiceEditorState(
    val isNew: Boolean = true,
    val menu: ServiceMenu? = null,
    val original: Service? = null,
    // Null until typed in, so an untouched name keeps all three of its translations.
    val name: String? = null,
    val description: String? = null,
    val categoryId: String? = null,
    val price: String = "",
    val visible: Boolean = true,
    val popular: Boolean = false,
    val photoKeys: List<String> = emptyList(),
    val sheet: EditorSheet? = null,
    val isSaving: Boolean = false,
) {
    val priceIqd: Long get() = price.toLongOrNull() ?: 0
    val category: ServiceCategory? get() = menu?.categories?.firstOrNull { it.id == categoryId }
    private val hasName: Boolean get() = name?.isNotBlank() ?: (original != null)
    val canSave: Boolean get() = menu != null && hasName && category != null && priceIqd > 0 && !isSaving
}

sealed interface ServiceEditorAction {
    data object OnBack : ServiceEditorAction
    data class OnNameChange(val value: String) : ServiceEditorAction
    data class OnDescriptionChange(val value: String) : ServiceEditorAction
    data class OnPriceChange(val value: String) : ServiceEditorAction
    data class OnVisibleChange(val visible: Boolean) : ServiceEditorAction
    data class OnPopularChange(val popular: Boolean) : ServiceEditorAction
    data object OnAddPhotoClick : ServiceEditorAction
    data class OnPickPhoto(val source: PhotoSource) : ServiceEditorAction
    data class OnPhotoPicked(val key: String) : ServiceEditorAction
    data class OnRemovePhoto(val key: String) : ServiceEditorAction
    data object OnCategoryClick : ServiceEditorAction
    data class OnCategoryPick(val categoryId: String) : ServiceEditorAction
    data object OnNewCategoryClick : ServiceEditorAction
    data class OnNewCategorySave(val name: String) : ServiceEditorAction
    data object OnManageCategoriesClick : ServiceEditorAction
    data object OnDeleteClick : ServiceEditorAction
    data object OnDeleteConfirm : ServiceEditorAction
    data object OnHideInstead : ServiceEditorAction
    data object OnSheetDismiss : ServiceEditorAction
    data object OnSaveClick : ServiceEditorAction
}

sealed interface ServiceEditorEvent {
    data object Close : ServiceEditorEvent
    data class ShowMessage(val message: UiText) : ServiceEditorEvent
}

class ServiceEditorViewModel(
    private val repository: ServicesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Read by key rather than toRoute(), which needs an Android Bundle and so breaks host tests.
    private val serviceId: String? = savedStateHandle[ServiceEditorRoute::serviceId.name]

    private val _state = MutableStateFlow(ServiceEditorState(isNew = serviceId == null))
    val state = _state.asStateFlow()

    private val eventChannel = Channel<ServiceEditorEvent>()
    val events = eventChannel.receiveAsFlow()

    private val picked = mutableSetOf<String>()
    // Photo keys the repository holds once this editor closes; null while unchanged since it opened.
    private var kept: List<String>? = null

    init {
        repository.menu.onEach { menu ->
            _state.update { current ->
                if (current.menu != null) return@update current.copy(menu = menu)
                // First menu: fill the form from the saved service, or start a new one in the first category.
                val service = menu.services.firstOrNull { it.id == serviceId }
                current.copy(
                    menu = menu,
                    original = service,
                    categoryId = service?.categoryId ?: menu.categories.firstOrNull()?.id,
                    price = service?.priceIqd?.toString().orEmpty(),
                    visible = service?.isVisible ?: true,
                    popular = service?.isPopular ?: false,
                    photoKeys = service?.photoKeys.orEmpty(),
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onAction(action: ServiceEditorAction) {
        when (action) {
            is ServiceEditorAction.OnNameChange -> _state.update { it.copy(name = action.value) }
            is ServiceEditorAction.OnDescriptionChange -> _state.update { it.copy(description = action.value) }
            is ServiceEditorAction.OnPriceChange -> _state.update { it.copy(price = action.value.filter(Char::isDigit).trimStart('0').take(MAX_PRICE_DIGITS)) }
            is ServiceEditorAction.OnVisibleChange -> _state.update { it.copy(visible = action.visible) }
            is ServiceEditorAction.OnPopularChange -> _state.update { it.copy(popular = action.popular) }
            ServiceEditorAction.OnCategoryClick -> _state.update { it.copy(sheet = EditorSheet.Category) }
            is ServiceEditorAction.OnCategoryPick -> _state.update { it.copy(categoryId = action.categoryId, sheet = null) }
            ServiceEditorAction.OnNewCategoryClick -> _state.update { it.copy(sheet = EditorSheet.NewCategory) }
            is ServiceEditorAction.OnNewCategorySave -> addCategory(action.name)
            ServiceEditorAction.OnDeleteClick -> _state.update { it.copy(sheet = EditorSheet.Delete) }
            ServiceEditorAction.OnSheetDismiss, ServiceEditorAction.OnManageCategoriesClick -> _state.update { it.copy(sheet = null) }
            ServiceEditorAction.OnDeleteConfirm -> delete()
            ServiceEditorAction.OnHideInstead -> {
                _state.update { it.copy(visible = false, sheet = null) }
                save()
            }
            ServiceEditorAction.OnSaveClick -> save()
            ServiceEditorAction.OnAddPhotoClick -> _state.update { it.copy(sheet = EditorSheet.AddPhoto) }
            is ServiceEditorAction.OnPickPhoto -> _state.update { it.copy(sheet = null) }
            is ServiceEditorAction.OnPhotoPicked -> {
                picked += action.key
                _state.update { if (it.photoKeys.size < MAX_SERVICE_PHOTOS) it.copy(photoKeys = it.photoKeys + action.key) else it }
            }
            is ServiceEditorAction.OnRemovePhoto -> _state.update { it.copy(photoKeys = it.photoKeys - action.key) }
            ServiceEditorAction.OnBack -> Unit
        }
    }

    private fun addCategory(name: String) {
        val menu = _state.value.menu ?: return
        if (name.isBlank()) return
        val category = ServiceCategory(newId(), typedText(name), nextColour(menu))
        viewModelScope.launch {
            repository.saveCategory(category)
                .onSuccess { _state.update { it.copy(categoryId = category.id, sheet = null) } }
                .onFailure { eventChannel.send(ServiceEditorEvent.ShowMessage(it.toUiText())) }
        }
    }

    private fun save() {
        val s = _state.value
        if (!s.canSave) return
        val original = s.original
        val service = Service(
            id = original?.id ?: newId(),
            name = s.name?.let(::typedText) ?: original?.name ?: return,
            description = s.description?.let(::typedText) ?: original?.description ?: LocalizedText("", "", ""),
            categoryId = s.categoryId ?: return,
            priceIqd = s.priceIqd.takeIf { it > 0 } ?: return,
            isVisible = s.visible,
            isPopular = s.popular,
            photoKeys = s.photoKeys,
            orderedThisMonth = original?.orderedThisMonth ?: 0,
            rating = original?.rating,
            reviewCount = original?.reviewCount ?: 0,
        )
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.saveService(service)
                .onSuccess {
                    kept = service.photoKeys
                    eventChannel.send(ServiceEditorEvent.Close)
                }
                .onFailure {
                    _state.update { st -> st.copy(isSaving = false) }
                    eventChannel.send(ServiceEditorEvent.ShowMessage(it.toUiText()))
                }
        }
    }

    private fun delete() {
        val id = _state.value.original?.id ?: return
        _state.update { it.copy(sheet = null, isSaving = true) }
        viewModelScope.launch {
            repository.deleteService(id)
                .onSuccess {
                    kept = emptyList()
                    eventChannel.send(ServiceEditorEvent.Close)
                }
                .onFailure {
                    _state.update { st -> st.copy(isSaving = false) }
                    eventChannel.send(ServiceEditorEvent.ShowMessage(it.toUiText()))
                }
        }
    }

    // Removed and unsaved photos are dropped only here, so backing out without saving keeps the service's own files.
    override fun onCleared() {
        val original = _state.value.original?.photoKeys.orEmpty()
        deletePhotoFiles(original + picked - (kept ?: original).toSet())
    }

    private companion object {
        const val MAX_PRICE_DIGITS = 9
        fun newId() = Random.nextLong().toULong().toString(36)
    }
}
