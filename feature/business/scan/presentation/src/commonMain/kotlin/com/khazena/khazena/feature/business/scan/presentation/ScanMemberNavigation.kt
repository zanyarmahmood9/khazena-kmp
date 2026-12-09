package com.khazena.khazena.feature.business.scan.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.khazena.khazena.core.designsystem.pushEnter
import com.khazena.khazena.core.designsystem.pushExit
import com.khazena.khazena.core.designsystem.pushPopEnter
import com.khazena.khazena.core.designsystem.pushPopExit
import kotlinx.serialization.Serializable

/** [enterCode] opens straight onto the backup-code sheet (B02b), from Home's "Enter code". */
@Serializable
data class ScanMemberRoute(val enterCode: Boolean = false)

@Serializable
data class BillRoute(val memberId: String)

@Serializable
data class ReceiptRoute(val receiptId: String)

fun NavGraphBuilder.scanMemberGraph(
    onBack: () -> Unit,
    onOpenBill: (memberId: String) -> Unit,
    onOpenReceipt: (receiptId: String) -> Unit,
    onAddService: () -> Unit,
    onScanNext: () -> Unit,
    onBackHome: () -> Unit,
) {
    composable<ScanMemberRoute>(
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
    ) { ScanMemberRoot(onClose = onBack, onOpenBill = onOpenBill, onBackHome = onBackHome) }
    composable<BillRoute>(
        enterTransition = { pushEnter() },
        exitTransition = { pushExit() },
        popEnterTransition = { pushPopEnter() },
        popExitTransition = { pushPopExit() },
    ) { BillRoot(onBack = onBack, onOpenReceipt = onOpenReceipt, onAddService = onAddService) }
    composable<ReceiptRoute>(
        enterTransition = { pushEnter() },
        popExitTransition = { pushPopExit() },
    ) { ReceiptRoot(onClose = onBackHome, onScanNext = onScanNext, onBackHome = onBackHome) }
}
