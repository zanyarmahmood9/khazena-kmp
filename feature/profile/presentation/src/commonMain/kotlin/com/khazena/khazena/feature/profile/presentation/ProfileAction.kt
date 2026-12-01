package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.core.domain.language.AppLanguage

sealed interface ProfileAction {
    data object OnRetry : ProfileAction
    data object OnRefresh : ProfileAction
    data object OnSignInClick : ProfileAction
    data object OnLanguageClick : ProfileAction
    data class OnPickLanguage(val language: AppLanguage) : ProfileAction
    data object OnApplyLanguage : ProfileAction
    data object OnDismissLanguageSheet : ProfileAction
    data object OnDemoModeClick : ProfileAction
    data object OnDemoSessionClick : ProfileAction
    data object OnDemoAppStatusClick : ProfileAction
    data object OnGalleryClick : ProfileAction
    data class OnNotificationsToggle(val enabled: Boolean) : ProfileAction
    data object OnPersonalDetailsClick : ProfileAction
    data object OnOrderHistoryClick : ProfileAction
    data object OnSavedPlacesClick : ProfileAction
    data object OnMembershipClick : ProfileAction
    data object OnInviteClick : ProfileAction
    data object OnCityClick : ProfileAction
    data object OnHelpClick : ProfileAction
    data object OnContactClick : ProfileAction
    data object OnTermsClick : ProfileAction
    data object OnJoinAsMerchantClick : ProfileAction
    data object OnLogOutClick : ProfileAction
    data object OnDeleteAccountClick : ProfileAction
}
