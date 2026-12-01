package com.khazena.khazena.feature.membership.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/** A Premium plan on Choose your membership (Figma 06a). */
data class MembershipPlan(
    val id: String,
    val name: LocalizedText,
    val tagline: LocalizedText,
    val months: Int,
    val priceIqd: Long,
    val originalPriceIqd: Long,
    val isBestValue: Boolean,
) {
    val savePercent: Int get() = ((originalPriceIqd - priceIqd) * 100 / originalPriceIqd).toInt()
    val monthlyIqd: Long get() = priceIqd / months
}

/** A cash invoice waiting for Khazena to collect the money (Figma 06c). */
data class Invoice(
    val number: String,
    val issuedOn: LocalDate,
    val payWithinHours: Int,
    val billedTo: String,
    val maskedPhone: String,
    val plan: MembershipPlan,
    val startsOn: LocalDate,
    val endsOn: LocalDate,
    val feesIqd: Long,
) {
    val discountIqd: Long get() = plan.originalPriceIqd - plan.priceIqd
    val totalIqd: Long get() = plan.priceIqd + feesIqd
}

/** Who to call to pay a submitted invoice (Figma 06d). */
data class SupportLine(val phone: String, val hours: LocalizedText, val isOpenNow: Boolean)

data class PendingInvoice(val invoice: Invoice, val support: SupportLine)

/** A friend's plan found by its invite code, before joining (Figma 06f). [memberNames] starts with the owner. */
data class SharedPlanInvite(
    val code: String,
    val ownerName: String,
    val plan: LocalizedText,
    val endsOn: LocalDate,
    val daysLeft: Int,
    val memberNames: List<String>,
    val seats: Int,
) {
    /** Seats for friends; the owner's own seat isn't one of them. */
    val seatsLeft: Int get() = (seats - (memberNames.size - 1)).coerceAtLeast(0)
}

/** The membership right after paying or joining (Figma 06e and 06g). */
data class ActiveMembership(
    val memberName: String,
    val memberId: String,
    val plan: LocalizedText,
    val validUntil: LocalDate,
    val daysLeft: Int,
    val paidIqd: Long?,
    val transactionId: String?,
    val paidAt: LocalDateTime?,
    val shared: SharedSeat?,
)

data class SharedSeat(val ownerName: String, val code: String, val seatsUsed: Int, val seats: Int)

interface MembershipRepository {
    /** True while the member has a Premium plan they can scan with. */
    val isActive: Flow<Boolean>

    suspend fun getPlans(): Result<List<MembershipPlan>, DataError>

    /** Charges the plan through FIB and switches Premium on. */
    suspend fun payWithFib(planId: String): Result<ActiveMembership, DataError>

    suspend fun createInvoice(planId: String): Result<Invoice, DataError>

    /** Sends the invoice to support; Premium stays off until the cash is collected. */
    suspend fun submitInvoice(invoiceNumber: String): EmptyResult<DataError>

    /** The submitted invoice still waiting for cash, or [DataError.Network.NOT_FOUND]. */
    suspend fun getPendingInvoice(): Result<PendingInvoice, DataError>

    /** [DataError.Network.NOT_FOUND] when no plan has this code, [DataError.Network.CONFLICT] when it has no free seat. */
    suspend fun findInvite(code: String): Result<SharedPlanInvite, DataError>

    suspend fun joinSharedPlan(code: String): Result<ActiveMembership, DataError>

    /** The member's plan, or null when they have none. */
    suspend fun getMembership(): Result<ActiveMembership?, DataError>
}
