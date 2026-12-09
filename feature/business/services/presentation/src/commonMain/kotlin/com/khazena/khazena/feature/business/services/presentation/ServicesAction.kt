package com.khazena.khazena.feature.business.services.presentation

sealed interface ServicesAction {
    data object OnRetry : ServicesAction
    data object OnRefresh : ServicesAction
    data class OnQueryChange(val query: String) : ServicesAction
    data class OnFilterSelect(val filter: MenuFilter) : ServicesAction
    data class OnVisibleChange(val serviceId: String, val visible: Boolean) : ServicesAction
    data object OnAddServiceClick : ServicesAction
    data class OnServiceClick(val serviceId: String) : ServicesAction
    data object OnManageCategoriesClick : ServicesAction
}
