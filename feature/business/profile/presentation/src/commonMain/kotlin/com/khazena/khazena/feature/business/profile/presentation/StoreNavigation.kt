package com.khazena.khazena.feature.business.profile.presentation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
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
data object StoreRoute

@Serializable
data object StoreDetailsRoute

@Serializable
data object StorePhotosRoute

@Serializable
data object StoreHoursRoute

@Serializable
data object StoreOfferRoute

@Serializable
data object StoreDocumentsRoute

@Serializable
data object StoreAgreementRoute

@Serializable
data object CloseBusinessRoute

@Serializable
data object BusinessClosedRoute

/** The Profile tab itself, inside the business shell (B05a). */
fun NavGraphBuilder.storeGraph(
    onOpenDetails: () -> Unit,
    onOpenHours: () -> Unit,
    onOpenOffer: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenAgreement: () -> Unit,
    onOpenHelp: () -> Unit,
    onSwitchToPersonal: () -> Unit,
    onCloseBusiness: () -> Unit,
) {
    composable<StoreRoute> {
        StoreRoot(onOpenDetails, onOpenHours, onOpenOffer, onOpenDocuments, onOpenAgreement, onOpenHelp, onSwitchToPersonal, onCloseBusiness)
    }
}

/** Pushed over the business tabs (B05b to B05j). */
fun NavGraphBuilder.storeScreensGraph(
    onBack: () -> Unit,
    onOpenPhotos: () -> Unit,
    onClosed: () -> Unit,
    onGoToPersonal: () -> Unit,
) {
    pushed<StoreDetailsRoute> { StoreDetailsRoot(onBack = onBack, onOpenPhotos = onOpenPhotos) }
    pushed<StorePhotosRoute> { StorePhotosRoot(onBack = onBack) }
    pushed<StoreHoursRoute> { HoursRoot(onBack = onBack) }
    pushed<StoreOfferRoute> { OfferRoot(onBack = onBack) }
    pushed<StoreDocumentsRoute> { DocumentsRoot(onBack = onBack) }
    pushed<StoreAgreementRoute> { AgreementRoot(onBack = onBack) }
    pushed<CloseBusinessRoute> { CloseBusinessRoot(onBack = onBack, onClosed = onClosed) }
    pushed<BusinessClosedRoute> { BusinessClosedScreen(onGoToPersonal) }
}

private inline fun <reified T : Any> NavGraphBuilder.pushed(noinline content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit) =
    composable<T>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
        content = content,
    )

/** Every pushed B05 screen, so the business shell slides out under them. */
fun NavDestination.isStoreScreen(): Boolean = hasRoute<StoreDetailsRoute>() || hasRoute<StorePhotosRoute>() || hasRoute<StoreHoursRoute>() ||
    hasRoute<StoreOfferRoute>() || hasRoute<StoreDocumentsRoute>() || hasRoute<StoreAgreementRoute>() || hasRoute<CloseBusinessRoute>() ||
    hasRoute<BusinessClosedRoute>()
