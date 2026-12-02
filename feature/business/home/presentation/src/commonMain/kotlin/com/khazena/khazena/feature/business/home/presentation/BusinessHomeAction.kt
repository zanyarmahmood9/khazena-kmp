package com.khazena.khazena.feature.business.home.presentation

sealed interface BusinessHomeAction {
    data object OnRetry : BusinessHomeAction
    data object OnRefresh : BusinessHomeAction
    data object OnSwitchAccountClick : BusinessHomeAction
    data object OnNotificationsClick : BusinessHomeAction
    data object OnSearchClick : BusinessHomeAction
    data object OnScanMemberClick : BusinessHomeAction
    data object OnEnterCodeClick : BusinessHomeAction
    data object OnOpenServicesClick : BusinessHomeAction
    data object OnOpenReportsClick : BusinessHomeAction
    data object OnOpenStoreClick : BusinessHomeAction
    data object OnDemoStageClick : BusinessHomeAction
    data object OnCityClick : BusinessHomeAction
    data class OnCityPick(val id: String) : BusinessHomeAction
    data object OnUseLocationClick : BusinessHomeAction
    data object OnCitySheetDismiss : BusinessHomeAction
}
