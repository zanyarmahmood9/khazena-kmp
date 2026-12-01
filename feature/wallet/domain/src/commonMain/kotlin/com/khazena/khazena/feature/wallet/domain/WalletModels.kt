package com.khazena.khazena.feature.wallet.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

data class WalletMembership(
    val memberName: String,
    val memberId: String,
    val plan: LocalizedText,
    val startedOn: LocalDate,
    val expiresOn: LocalDate,
    /** Shown on the renew banner once expired (Figma 04d). */
    val renewal: RenewalOffer?,
) {
    /** Negative once expired; 0 is its last day. */
    fun daysLeft(today: LocalDate): Int = today.daysUntil(expiresOn)

    /** How much of the plan has been used, 0..1, for the card's progress bar. */
    fun progress(today: LocalDate): Float {
        val total = startedOn.daysUntil(expiresOn).coerceAtLeast(1)
        return (startedOn.daysUntil(today).toFloat() / total).coerceIn(0f, 1f)
    }
}

data class RenewalOffer(val plan: LocalizedText, val priceIqd: Long, val discountPercent: Int)

data class MonthlySaving(val month: LocalizedText, val savedIqd: Long)

data class ReceiptLine(val label: LocalizedText, val amountIqd: Long)

/** A scanned visit and its itemised receipt (Figma 04b). [whenLabel] is the short "Today · 2:14 PM". */
data class Visit(
    val id: String,
    val storeId: String,
    val storeName: LocalizedText,
    val photoKey: String,
    val date: LocalDate,
    val whenLabel: LocalizedText,
    val category: VisitCategory,
    /** "4 items", "Full wash": the short line under the store on Order history (Figma 05d). */
    val summary: LocalizedText,
    val address: LocalizedText,
    val discountPercent: Int,
    val items: List<ReceiptLine>,
    val paymentMethod: LocalizedText,
    val receiptNumber: String,
    val cashier: String,
) {
    val subtotalIqd: Long get() = items.sumOf { it.amountIqd }
    val savedIqd: Long get() = subtotalIqd * discountPercent / 100
    val paidIqd: Long get() = subtotalIqd - savedIqd
}

/** A membership payment and its receipt (Figma 04c). */
data class PaymentReceipt(
    val id: String,
    val title: LocalizedText,
    val plan: LocalizedText,
    val paidOn: LocalDate,
    val paidAtLabel: LocalizedText,
    val validLabel: LocalizedText,
    val autoRenewal: Boolean,
    val priceIqd: Long,
    val offer: LocalizedText?,
    val chargedIqd: Long,
    val method: LocalizedText,
    val reference: String,
    val transactionId: String,
    val invoiceNumber: String,
)

data class Wallet(
    val membership: WalletMembership,
    val totalSavedIqd: Long,
    /** What the current plan cost, for "2.5× your plan". */
    val planPriceIqd: Long,
    val monthlySavings: List<MonthlySaving>,
    val visitCount: Int,
    val placeCount: Int,
    val averageDiscountPercent: Int,
    val recentVisits: List<Visit>,
    val payments: List<PaymentReceipt>,
)

data class VisitCategory(val id: String, val name: LocalizedText)

/** Everything on Order history (Figma 05d): lifetime totals and every visit, newest first. */
data class OrderHistory(val visitCount: Int, val savedIqd: Long, val spentIqd: Long, val visits: List<Visit>)

interface WalletRepository {
    /** Emits when the membership changes (bought, joined), so an open wallet reloads. */
    val membershipChanges: Flow<Unit>
    suspend fun getWallet(): Result<Wallet, DataError>
    suspend fun getVisit(id: String): Result<Visit, DataError>
    suspend fun getOrderHistory(): Result<OrderHistory, DataError>
    suspend fun getPayment(id: String): Result<PaymentReceipt, DataError>
}
