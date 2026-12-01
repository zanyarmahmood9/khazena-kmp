package com.khazena.khazena.feature.scanme.presentation

import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.scanme.domain.ConfirmedVisit
import com.khazena.khazena.feature.scanme.domain.MemberCode
import com.khazena.khazena.feature.scanme.domain.Membership
import com.khazena.khazena.feature.scanme.domain.MerchantScan

data class ScanMeState(
    val membership: ContentState<Membership> = ContentState(),
    val daysLeft: Int = 0,
    val code: MemberCode? = null,
    val isGeneratingCode: Boolean = false,
    val scan: MerchantScan? = null,
    /** Set once the merchant confirms the bill; the 07b sheet shows until the member acts on it or dismisses it. */
    val confirmedVisit: ConfirmedVisit? = null,
    val isVisitSheetOpen: Boolean = false,
) {
    val isExpired: Boolean get() = daysLeft < 0
}
