package com.khazena.khazena.feature.business.services.presentation

import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.business.services.domain.ServiceMenu

data class ServicesState(
    val content: ContentState<ServiceMenu> = ContentState(),
    // The store name and count for the header, also while the menu is empty (B03c).
    val menu: ServiceMenu? = null,
    val query: String = "",
    val filter: MenuFilter = MenuFilter.All,
)
