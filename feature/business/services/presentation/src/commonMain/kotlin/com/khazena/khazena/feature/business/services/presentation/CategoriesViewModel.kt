package com.khazena.khazena.feature.business.services.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.onFailure
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.toUiText
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import com.khazena.khazena.feature.business.services.domain.ServicesRepository
import kotlin.random.Random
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

sealed interface CategorySheet {
    data object Add : CategorySheet
    data class Edit(val id: String) : CategorySheet
}

data class CategoriesState(val menu: ServiceMenu? = null, val sheet: CategorySheet? = null)

sealed interface CategoriesAction {
    data object OnBack : CategoriesAction
    data object OnAddClick : CategoriesAction
    data class OnEditClick(val id: String) : CategoriesAction
    data object OnSheetDismiss : CategoriesAction
    data class OnSave(val name: String?, val colour: CategoryColour) : CategoriesAction
    data object OnDelete : CategoriesAction
    data class OnMove(val from: Int, val to: Int) : CategoriesAction
}

class CategoriesViewModel(private val repository: ServicesRepository) : ViewModel() {

    private val sheet = MutableStateFlow<CategorySheet?>(null)
    private val messages = Channel<UiText>()
    val events = messages.receiveAsFlow()

    val state = combine(repository.menu, sheet) { menu, sheet -> CategoriesState(menu, sheet) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), CategoriesState())

    fun onAction(action: CategoriesAction) {
        when (action) {
            CategoriesAction.OnAddClick -> sheet.value = CategorySheet.Add
            is CategoriesAction.OnEditClick -> sheet.value = CategorySheet.Edit(action.id)
            CategoriesAction.OnSheetDismiss -> sheet.value = null
            is CategoriesAction.OnSave -> save(action.name, action.colour)
            CategoriesAction.OnDelete -> (sheet.value as? CategorySheet.Edit)?.let { edit ->
                sheet.value = null
                run { repository.deleteCategory(edit.id) }
            }
            is CategoriesAction.OnMove -> if (action.from != action.to) run { repository.moveCategory(action.from, action.to) }
            CategoriesAction.OnBack -> Unit
        }
    }

    private fun save(name: String?, colour: CategoryColour) {
        val target = sheet.value ?: return
        val menu = state.value.menu ?: return
        sheet.value = null
        val category = when (target) {
            // B03h has no colour picker: new categories take the next swatch in turn.
            CategorySheet.Add -> ServiceCategory(Random.nextLong().toULong().toString(36), typedText(name ?: return), nextColour(menu))
            is CategorySheet.Edit -> menu.categories.firstOrNull { it.id == target.id }?.let { current ->
                current.copy(name = name?.let(::typedText) ?: current.name, colour = colour)
            } ?: return
        }
        run { repository.saveCategory(category) }
    }

    private fun run(call: suspend () -> EmptyResult<DataError>) {
        viewModelScope.launch { call().onFailure { messages.send(it.toUiText()) } }
    }
}
