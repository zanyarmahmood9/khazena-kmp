package com.khazena.khazena.feature.business.services.presentation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import com.khazena.khazena.core.presentation.navigation.pushedComposable

@Serializable
data object ServicesRoute

/** B03b when [serviceId] is null, B03d otherwise. */
@Serializable
data class ServiceEditorRoute(val serviceId: String? = null)

@Serializable
data object ServiceCategoriesRoute

fun NavGraphBuilder.servicesGraph(
    onAddService: () -> Unit,
    onEditService: (String) -> Unit,
    onManageCategories: () -> Unit,
) {
    composable<ServicesRoute> { ServicesRoot(onAddService, onEditService, onManageCategories) }
}

/** Pushed over the business tabs. */
fun NavGraphBuilder.serviceScreensGraph(onBack: () -> Unit, onManageCategories: () -> Unit) {
    pushedComposable<ServiceEditorRoute> { ServiceEditorRoot(onClose = onBack, onManageCategories = onManageCategories) }
    pushedComposable<ServiceCategoriesRoute> { CategoriesRoot(onBack = onBack) }
}

fun NavDestination.isServiceScreen(): Boolean = hasRoute<ServiceEditorRoute>() || hasRoute<ServiceCategoriesRoute>()
