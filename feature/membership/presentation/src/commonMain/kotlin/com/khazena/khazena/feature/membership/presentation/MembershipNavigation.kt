package com.khazena.khazena.feature.membership.presentation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.KhazenaMotion
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

@Serializable
data object MembershipPlansRoute

@Serializable
data class InvoiceRoute(val planId: String)

@Serializable
data object CallToPayRoute

@Serializable
data object JoinPlanRoute

@Serializable
data object MembershipActivatedRoute

/** The membership flow (Figma 06a–06g), pushed over the tabs. */
fun NavGraphBuilder.membershipGraph(
    onBack: () -> Unit,
    onOpenInvoice: (planId: String) -> Unit,
    onOpenJoin: () -> Unit,
    onInvoiceSubmitted: () -> Unit,
    onActivated: () -> Unit,
    onBackToWallet: () -> Unit,
    onShowQr: () -> Unit,
    onStartExploring: () -> Unit,
) {
    composable<MembershipPlansRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { PlansRoot(onClose = onBack, onOpenInvoice = onOpenInvoice, onOpenJoin = onOpenJoin, onActivated = onActivated) }
    composable<InvoiceRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { InvoiceRoot(onBack = onBack, onSubmitted = onInvoiceSubmitted) }
    composable<CallToPayRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { CallToPayRoot(onClose = onBackToWallet) }
    composable<JoinPlanRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { JoinPlanRoot(onClose = onBack, onJoined = onActivated) }
    composable<MembershipActivatedRoute>(
        enterTransition = { fadeIn(tween(KhazenaMotion.LONG)) },
        exitTransition = { fadeOut(tween(KhazenaMotion.MEDIUM)) },
    ) { ActivatedRoot(onShowQr = onShowQr, onStartExploring = onStartExploring) }
}
