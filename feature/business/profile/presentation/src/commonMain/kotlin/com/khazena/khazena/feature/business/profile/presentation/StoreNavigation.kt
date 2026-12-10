package com.khazena.khazena.feature.business.profile.presentation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import com.khazena.khazena.core.presentation.navigation.pushedComposable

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
    pushedComposable<StoreDetailsRoute> { StoreDetailsRoot(onBack = onBack, onOpenPhotos = onOpenPhotos) }
    pushedComposable<StorePhotosRoute> { StorePhotosRoot(onBack = onBack) }
    pushedComposable<StoreHoursRoute> { HoursRoot(onBack = onBack) }
    pushedComposable<StoreOfferRoute> { OfferRoot(onBack = onBack) }
    pushedComposable<StoreDocumentsRoute> { DocumentsRoot(onBack = onBack) }
    pushedComposable<StoreAgreementRoute> { AgreementRoot(onBack = onBack) }
    pushedComposable<CloseBusinessRoute> { CloseBusinessRoot(onBack = onBack, onClosed = onClosed) }
    pushedComposable<BusinessClosedRoute> { BusinessClosedScreen(onGoToPersonal) }
}

/** Every pushed B05 screen, so the business shell slides out under them. */
fun NavDestination.isStoreScreen(): Boolean = hasRoute<StoreDetailsRoute>() || hasRoute<StorePhotosRoute>() || hasRoute<StoreHoursRoute>() ||
    hasRoute<StoreOfferRoute>() || hasRoute<StoreDocumentsRoute>() || hasRoute<StoreAgreementRoute>() || hasRoute<CloseBusinessRoute>() ||
    hasRoute<BusinessClosedRoute>()
