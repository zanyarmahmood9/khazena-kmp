package com.khazena.khazena.feature.business.scan.data

import com.khazena.khazena.core.data.demo.DemoCatalog
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.map
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.business.scan.domain.BillLine
import com.khazena.khazena.feature.business.scan.domain.CodeCheck
import com.khazena.khazena.feature.business.scan.domain.MEMBER_CODE_LENGTH
import com.khazena.khazena.feature.business.scan.domain.Receipt
import com.khazena.khazena.feature.business.scan.domain.ScanMemberRepository
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import com.khazena.khazena.feature.business.scan.domain.normalizeMemberCode
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

// shortcut: no backend yet. Any live Scan Me code (4821 0937 + two letters) verifies as Bandy; any other well-formed
// code reads as expired, anything else as not ours. The Empty demo mode stands in for an expired membership (B02f).
// Supabase: an edge function checks the signed short-lived code and writes the receipt.
class FakeScanMemberRepository(private val demo: DemoDataSettings) : ScanMemberRepository {

    private val members = mutableMapOf<String, ScannedMember>()
    private val receipts = mutableMapOf<String, Receipt>()
    private var nextReceipt = 417

    override suspend fun check(code: String): Result<CodeCheck, DataError> {
        val normalized = normalizeMemberCode(code)
        val wellFormed = normalized.length == MEMBER_CODE_LENGTH && normalized.all { it in CodeAlphabet }
        if (!wellFormed) return demo.demoResult(CodeCheck.NotRecognised) { CodeCheck.NotRecognised }
        // null stands for the Empty demo mode, so the expired member is only built when that mode is on.
        return demo.demoResult<CodeCheck?>(empty = null) {
            if (normalized.startsWith(LiveCodePrefix)) CodeCheck.Verified(remember(member(OneYear))) else CodeCheck.CodeExpired
        }.map { it ?: CodeCheck.MembershipExpired(remember(member(SixMonth)), LocalDate(2026, 10, 12)) }
    }

    override fun member(id: String): ScannedMember? = members[id]

    override suspend fun createReceipt(memberId: String, lines: List<BillLine>, subtotalIqd: Long): Result<Receipt, DataError> {
        val member = members[memberId] ?: return Result.Error(DataError.Local.UNKNOWN)
        val result = demo.demoResult(empty = Unit) {}
        if (result is Result.Error) return result
        return Result.Success(newReceipt(member, lines, subtotalIqd).also { receipts[it.id] = it })
    }

    override fun receipt(id: String): Receipt? = receipts[id]

    private fun newReceipt(member: ScannedMember, lines: List<BillLine>, subtotalIqd: Long): Receipt {
        val now = Clock.System.now()
        val date = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
        val number = "KZ-R-${date.year}${pad(date.month.ordinal + 1)}${pad(date.day)}-${(nextReceipt++).toString().padStart(4, '0')}"
        return Receipt(number, number, member, lines, subtotalIqd, Cashier, now)
    }

    private fun member(plan: LocalizedText) = ScannedMember(
        id = "m${members.size + 1}",
        name = "Bandy Kamal",
        initials = "BK",
        plan = plan,
        discountPercent = DemoCatalog.merchants.first().discountPercent,
        verifiedAt = Clock.System.now(),
    )

    private fun remember(member: ScannedMember) = member.also { members[it.id] = it }
}

private fun pad(value: Int) = value.toString().padStart(2, '0')

private const val LiveCodePrefix = "48210937"
private const val Cashier = "Hemn A."
private const val CodeAlphabet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
private val OneYear = LocalizedText("پریمیۆمی ساڵانە", "1-Year Premium", "بريميوم سنوي")
private val SixMonth = LocalizedText("٦ مانگ", "6-Month", "6 أشهر")
