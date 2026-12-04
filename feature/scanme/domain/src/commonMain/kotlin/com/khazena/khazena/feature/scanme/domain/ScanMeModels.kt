package com.khazena.khazena.feature.scanme.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlin.time.Duration

data class Membership(
    val memberName: String,
    val initials: String,
    val plan: LocalizedText,
    val expiresOn: LocalDate,
    /** What renewing costs, shown under Renew once the membership has expired (Figma 08d). */
    val renewal: RenewalOffer? = null,
) {
    /** Negative once it has expired; 0 is its last day. */
    fun daysLeft(today: LocalDate): Int = today.daysUntil(expiresOn)
}

data class RenewalOffer(val plan: LocalizedText, val priceIqd: Long, val discountPercent: Int)

/** [code] is what the QR encodes and what the cashier can type if the camera fails; it stops working after [validFor]. */
data class MemberCode(val code: String, val validFor: Duration)

data class MerchantScan(val storeId: String, val storeName: LocalizedText, val discountPercent: Int)

/** The merchant entered the bill for a scan: the visit now counts, and the member may review it (Figma 07b). */
data class ConfirmedVisit(
    val storeId: String,
    val storeName: LocalizedText,
    val paidIqd: Long,
    val savedIqd: Long,
    val discountPercent: Int,
)

interface ScanMeRepository {
    suspend fun getMembership(): Result<Membership, DataError>
    suspend fun getMemberCode(): Result<MemberCode, DataError>

    /** Emits when a merchant scans the member's current code. */
    val scans: Flow<MerchantScan>

    /** Emits once the merchant has entered the bill for the latest scan. */
    val confirmations: Flow<ConfirmedVisit>
}
