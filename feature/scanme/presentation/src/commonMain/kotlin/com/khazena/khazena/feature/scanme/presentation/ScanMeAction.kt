package com.khazena.khazena.feature.scanme.presentation

sealed interface ScanMeAction {
    data object OnRetry : ScanMeAction
    data object OnBackClick : ScanMeAction
    data object OnRenewClick : ScanMeAction
    /** 0 means Write a review without picking stars first. */
    data class OnReviewVisitClick(val rating: Int) : ScanMeAction
    data object OnVisitSheetDismiss : ScanMeAction
}
