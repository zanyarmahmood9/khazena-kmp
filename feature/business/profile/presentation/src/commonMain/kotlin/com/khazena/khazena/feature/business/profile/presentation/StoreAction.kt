package com.khazena.khazena.feature.business.profile.presentation

import com.khazena.khazena.core.domain.language.AppLanguage

sealed interface StoreAction {
    data object OnRetry : StoreAction
    data object OnRefresh : StoreAction
    data object OnStoreDetailsClick : StoreAction
    data object OnLocationClick : StoreAction
    data object OnOfferClick : StoreAction
    data object OnDocumentsClick : StoreAction
    data object OnLanguageClick : StoreAction
    data class OnPickLanguage(val language: AppLanguage) : StoreAction
    data object OnApplyLanguage : StoreAction
    data object OnDismissLanguageSheet : StoreAction
    data class OnNotificationsToggle(val enabled: Boolean) : StoreAction
    data object OnHelpClick : StoreAction
    data object OnAgreementClick : StoreAction
    data object OnSwitchToPersonalClick : StoreAction
    data object OnLogOutClick : StoreAction
    data object OnLogOutConfirm : StoreAction
    data object OnLogOutDismiss : StoreAction
    data object OnCloseBusinessClick : StoreAction
}
