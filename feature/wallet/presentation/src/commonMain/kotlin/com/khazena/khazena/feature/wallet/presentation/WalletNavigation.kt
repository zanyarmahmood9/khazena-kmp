package com.khazena.khazena.feature.wallet.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

@Serializable
data object WalletRoute

@Serializable
data class VisitReceiptRoute(val visitId: String)

@Serializable
data class PaymentReceiptRoute(val paymentId: String)

@Serializable
data object OrderHistoryRoute

/** The tab itself, inside the customer shell. */
fun NavGraphBuilder.walletGraph(
    onScanMe: () -> Unit,
    onOpenVisit: (String) -> Unit,
    onOpenPayment: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenOrderHistory: () -> Unit,
) {
    composable<WalletRoute> { WalletRoot(onScanMe, onOpenVisit, onOpenPayment, onOpenNotifications, onOpenPlans, onOpenOrderHistory) }
}

/** The receipts, pushed over the tabs like the store page. */
fun NavGraphBuilder.walletReceiptsGraph(onBack: () -> Unit, onRateVisit: (storeId: String) -> Unit, onOpenVisit: (String) -> Unit) {
    composable<OrderHistoryRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { OrderHistoryRoot(onBack, onOpenVisit) }
    composable<VisitReceiptRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { VisitReceiptRoot(onBack, onRateVisit) }
    composable<PaymentReceiptRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { PaymentReceiptRoot(onBack) }
}
