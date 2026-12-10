package com.khazena.khazena.feature.notifications.presentation

import androidx.navigation.NavGraphBuilder
import com.khazena.khazena.feature.notifications.domain.NotificationTarget
import kotlinx.serialization.Serializable
import com.khazena.khazena.core.presentation.navigation.pushedComposable

@Serializable
data object NotificationsRoute

/** Pushed over the tabs from the bell on Home and Wallet. */
fun NavGraphBuilder.notificationsGraph(onBack: () -> Unit, onExplore: () -> Unit, onOpenTarget: (NotificationTarget) -> Unit) {
    pushedComposable<NotificationsRoute> { NotificationsRoot(onBack, onExplore, onOpenTarget) }
}
