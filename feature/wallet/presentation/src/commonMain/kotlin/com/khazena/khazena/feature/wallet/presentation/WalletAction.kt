package com.khazena.khazena.feature.wallet.presentation

sealed interface WalletAction {
    data object OnRetry : WalletAction
    data object OnRefresh : WalletAction
    data object OnNotificationsClick : WalletAction
    data object OnShowQrClick : WalletAction
    data object OnManagePlanClick : WalletAction
    data object OnRenewClick : WalletAction
    data object OnSeeAllVisitsClick : WalletAction
    data class OnVisitClick(val id: String) : WalletAction
    data class OnPaymentClick(val id: String) : WalletAction
}
