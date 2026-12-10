package com.khazena.khazena.feature.business.scan.presentation

sealed interface ScanMemberAction {
    data object OnCloseClick : ScanMemberAction
    data class OnCodeScanned(val code: String) : ScanMemberAction
    data object OnEnterCodeClick : ScanMemberAction
    data object OnTorchClick : ScanMemberAction
    data class OnTypedCodeChange(val code: String) : ScanMemberAction
    data object OnVerifyClick : ScanMemberAction
    data object OnSheetDismiss : ScanMemberAction
    data object OnBackHomeClick : ScanMemberAction
}
