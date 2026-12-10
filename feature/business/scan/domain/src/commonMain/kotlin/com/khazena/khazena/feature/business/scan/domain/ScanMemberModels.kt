package com.khazena.khazena.feature.business.scan.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

data class ScannedMember(
    val id: String,
    val name: String,
    val initials: String,
    val plan: LocalizedText,
    val discountPercent: Int,
    val verifiedAt: Instant,
)

sealed interface CodeCheck {
    data class Verified(val member: ScannedMember) : CodeCheck
    data class MembershipExpired(val member: ScannedMember, val endedOn: LocalDate) : CodeCheck
    data object CodeExpired : CodeCheck
    data object NotRecognised : CodeCheck
}

data class BillLine(val name: LocalizedText, val quantity: Int, val unitPriceIqd: Long) {
    val totalIqd: Long get() = unitPriceIqd * quantity
}

data class Receipt(
    val id: String,
    val number: String,
    val member: ScannedMember,
    val lines: List<BillLine>,
    val subtotalIqd: Long,
    val cashier: String,
    val createdAt: Instant,
) {
    val discountIqd: Long get() = memberDiscount(subtotalIqd, member.discountPercent)
    val totalIqd: Long get() = subtotalIqd - discountIqd
}

fun memberDiscount(subtotalIqd: Long, percent: Int): Long = subtotalIqd * percent / 100

const val MEMBER_CODE_LENGTH = 10

/** What a cashier may type or a QR may carry: letters and digits only, upper-cased, separators dropped. */
fun normalizeMemberCode(raw: String): String = raw.map(::asciiDigit).filter { it in '0'..'9' || it in 'A'..'Z' || it in 'a'..'z' }
    .joinToString("").uppercase()

// Cashiers on a Kurdish or Arabic keyboard type ٠-٩ (Arabic-Indic) or ۰-۹ (Extended Arabic-Indic).
private fun asciiDigit(c: Char): Char = when (c) {
    in '\u0660'..'\u0669' -> '0' + (c - '\u0660')
    in '\u06F0'..'\u06F9' -> '0' + (c - '\u06F0')
    else -> c
}

interface ScanMemberRepository {
    suspend fun check(code: String): Result<CodeCheck, DataError>
    fun member(id: String): ScannedMember?
    suspend fun createReceipt(memberId: String, lines: List<BillLine>, subtotalIqd: Long): Result<Receipt, DataError>
    fun receipt(id: String): Receipt?
}
