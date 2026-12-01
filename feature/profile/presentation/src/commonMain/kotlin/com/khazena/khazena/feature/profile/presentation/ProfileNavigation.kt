package com.khazena.khazena.feature.profile.presentation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import androidx.compose.animation.core.tween
import kotlinx.serialization.Serializable

@Serializable
data object ProfileRoute

@Serializable
data object PersonalDetailsRoute

@Serializable
data object DeleteAccountRoute

@Serializable
data object HelpRoute

@Serializable
data object InviteRoute

@Serializable
data object SavedPlacesRoute

@Serializable
data class AccountDeletedRoute(val firstName: String)

/** The tab itself, inside the customer shell. */
fun NavGraphBuilder.profileGraph(
    onSignIn: () -> Unit,
    onOpenGallery: (() -> Unit)?,
    onOpenPersonalDetails: () -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onOpenWallet: () -> Unit,
    onJoinAsMerchant: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenInvite: () -> Unit,
    onOpenSavedPlaces: () -> Unit,
    onDemoAppStatus: (() -> Unit)?,
) {
    composable<ProfileRoute> {
        ProfileRoot(
            onSignIn, onOpenGallery, onOpenPersonalDetails, onOpenDeleteAccount, onOpenWallet, onJoinAsMerchant,
            onOpenOrderHistory, onOpenHelp, onOpenInvite, onOpenSavedPlaces, onDemoAppStatus,
        )
    }
}

/** Pushed over the tabs. */
fun NavGraphBuilder.profileScreensGraph(
    onBack: () -> Unit,
    onAccountDeleted: (firstName: String) -> Unit,
    onLoggedOut: () -> Unit,
    onDone: () -> Unit,
    onOpenStore: (String) -> Unit,
    onExplore: () -> Unit,
) {
    composable<SavedPlacesRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { SavedPlacesRoot(onBack = onBack, onOpenStore = onOpenStore, onExplore = onExplore) }
    composable<PersonalDetailsRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { PersonalDetailsRoot(onBack = onBack, onSaved = onBack) }
    composable<HelpRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { HelpRoot(onBack) }
    composable<InviteRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { InviteRoot(onBack) }
    composable<DeleteAccountRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { fadeOut(tween(KhazenaMotion.MEDIUM)) },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { DeleteAccountRoot(onBack = onBack, onDeleted = onAccountDeleted, onLoggedOut = onLoggedOut) }
    composable<AccountDeletedRoute>(
        enterTransition = { fadeIn(tween(KhazenaMotion.LONG)) },
        exitTransition = { fadeOut(tween(KhazenaMotion.MEDIUM)) },
    ) { entry -> AccountDeletedScreen(entry.toRoute<AccountDeletedRoute>().firstName, onDone) }
}
