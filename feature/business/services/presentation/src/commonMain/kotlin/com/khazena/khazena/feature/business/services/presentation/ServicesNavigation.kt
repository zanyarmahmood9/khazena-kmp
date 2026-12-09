package com.khazena.khazena.feature.business.services.presentation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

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
    composable<ServiceEditorRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { ServiceEditorRoot(onClose = onBack, onManageCategories = onManageCategories) }
    composable<ServiceCategoriesRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { CategoriesRoot(onBack = onBack) }
}

fun NavDestination.isServiceScreen(): Boolean = hasRoute<ServiceEditorRoute>() || hasRoute<ServiceCategoriesRoute>()
