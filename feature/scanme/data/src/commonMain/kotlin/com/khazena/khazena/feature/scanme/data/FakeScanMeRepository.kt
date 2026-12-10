package com.khazena.khazena.feature.scanme.data

import com.khazena.khazena.core.data.demo.DemoMembershipLedger
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.scanme.domain.ConfirmedVisit
import com.khazena.khazena.feature.scanme.domain.MemberCode
import com.khazena.khazena.feature.scanme.domain.Membership
import com.khazena.khazena.feature.scanme.domain.MerchantScan
import com.khazena.khazena.feature.scanme.domain.RenewalOffer
import com.khazena.khazena.feature.scanme.domain.ScanMeRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

// shortcut: no backend yet. Codes are random, a demo scan by Azmar Grill arrives 12 seconds after the screen opens,
// and its bill is confirmed 6 seconds after that. Supabase: membership row, a signed short-lived code from an edge
// function, and scans plus bill confirmations over Realtime.
// The Empty demo mode stands in for an expired membership (Figma 08d).
class FakeScanMeRepository(private val demo: DemoDataSettings, private val ledger: DemoMembershipLedger) : ScanMeRepository {

    override suspend fun getMembership(): Result<Membership, DataError> {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        // A plan bought or joined in this session wins over the demo mode.
        ledger.plan.value?.let { active ->
            val membership = Membership("Bandy Kamal", "BK", active.plan, today.plus(DatePeriod(days = active.days)))
            return demo.demoResult(membership) { membership }
        }
        return demo.demoResult(
            empty = Membership(
                "Bandy Kamal", "BK", SixMonth, LocalDate(2026, 10, 12).coerceAtMost(today.plus(DatePeriod(days = -1))),
                renewal = RenewalOffer(OneYear, 75_000, 50),
            ),
        ) { Membership("Bandy Kamal", "BK", OneYear, today.plus(DatePeriod(days = 345))) }
    }

    override suspend fun getMemberCode(): Result<MemberCode, DataError> = demo.demoResult(MemberCode("", CodeLifetime)) {
        val suffix = List(2) { CodeAlphabet[Random.nextInt(CodeAlphabet.length)] }.joinToString("")
        MemberCode("4821 · 0937 · $suffix", CodeLifetime)
    }

    override val scans: Flow<MerchantScan> = flow {
        delay(12.seconds)
        emit(MerchantScan("azmar", Azmar, 30))
    }

    // Matches the reviewable visit in FakeReviewRepository: 21,000 IQD paid, 9,000 saved.
    override val confirmations: Flow<ConfirmedVisit> = flow {
        delay(6.seconds)
        emit(ConfirmedVisit("azmar", Azmar, paidIqd = 21_000, savedIqd = 9_000, discountPercent = 30))
    }
}

private val CodeLifetime = 30.seconds

// No 0/O or 1/I, so a cashier typing the code can't mix them up.
private const val CodeAlphabet = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"

private val Azmar = LocalizedText("ئازمەڕ گریل", "Azmar Grill", "أزمر غريل")
private val OneYear = LocalizedText("پریمیۆمی ساڵانە", "1-Year Premium", "بريميوم سنوي")
private val SixMonth = LocalizedText("٦ مانگ", "6-Month", "6 أشهر")
