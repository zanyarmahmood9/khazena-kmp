package com.khazena.khazena.feature.business.scan.presentation

import com.khazena.khazena.feature.business.scan.domain.MEMBER_CODE_LENGTH
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import kotlinx.datetime.LocalDate

enum class ScanPhase { Scanning, Checking, Verified }

sealed interface ScanSheet {
    data object EnterCode : ScanSheet
    data class MembershipExpired(val member: ScannedMember, val endedOn: LocalDate) : ScanSheet
    data object CodeExpired : ScanSheet
    data object NotRecognised : ScanSheet
}

data class ScanMemberState(
    val phase: ScanPhase = ScanPhase.Scanning,
    val sheet: ScanSheet? = null,
    val typedCode: String = "",
    val torchOn: Boolean = false,
) {
    val canVerify: Boolean get() = typedCode.length == MEMBER_CODE_LENGTH && phase == ScanPhase.Scanning
    val isError: Boolean get() = sheet != null && sheet != ScanSheet.EnterCode
}
