package com.khazena.khazena.feature.notifications.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import com.khazena.khazena.feature.notifications.domain.NotificationTarget
import kotlinx.serialization.Serializable

@Serializable
data object NotificationsRoute

/** Pushed over the tabs from the bell on Home and Wallet. */
fun NavGraphBuilder.notificationsGraph(onBack: () -> Unit, onExplore: () -> Unit, onOpenTarget: (NotificationTarget) -> Unit) {
    composable<NotificationsRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { NotificationsRoot(onBack, onExplore, onOpenTarget) }
}
