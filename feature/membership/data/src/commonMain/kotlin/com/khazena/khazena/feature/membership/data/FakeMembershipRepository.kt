package com.khazena.khazena.feature.membership.data

import com.khazena.khazena.core.data.demo.DemoActivePlan
import com.khazena.khazena.core.data.demo.DemoMembershipLedger
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.onSuccess
import com.khazena.khazena.core.domain.demo.DemoDataMode
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.membership.domain.ActiveMembership
import com.khazena.khazena.feature.membership.domain.Invoice
import com.khazena.khazena.feature.membership.domain.MembershipPlan
import com.khazena.khazena.feature.membership.domain.MembershipRepository
import com.khazena.khazena.feature.membership.domain.PendingInvoice
import com.khazena.khazena.feature.membership.domain.SharedPlanInvite
import com.khazena.khazena.feature.membership.domain.SharedSeat
import com.khazena.khazena.feature.membership.domain.SupportLine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.random.Random
import kotlin.time.Clock

// shortcut: plans, invoices and invite codes are fixed demo data, and paying always succeeds. The Empty demo mode is a
// member without Premium, as on Wallet and Scan Me. Supabase: plans table, an FIB checkout edge function, invoices for
// cash collection, and plan_members rows when an invite code is redeemed.
class FakeMembershipRepository(
    private val demo: DemoDataSettings,
    private val ledger: DemoMembershipLedger,
) : MembershipRepository {

    private var lastActivation: ActiveMembership? = null
    private val drafts = mutableMapOf<String, Invoice>()
    private var pending: Invoice? = null

    override val isActive: Flow<Boolean> = combine(demo.mode, ledger.plan) { mode, plan -> plan != null || mode != DemoDataMode.Empty }

    override suspend fun getPlans(): Result<List<MembershipPlan>, DataError> = demo.demoResult(Plans) { Plans }

    override suspend fun payWithFib(planId: String): Result<ActiveMembership, DataError> {
        val plan = Plans.firstOrNull { it.id == planId } ?: return Result.Error(DataError.Network.NOT_FOUND)
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val days = now.date.daysUntil(now.date.plus(DatePeriod(months = plan.months)))
        val membership = ActiveMembership(
            memberName = MEMBER_NAME,
            memberId = MEMBER_ID,
            plan = plan.name,
            validUntil = now.date.plus(DatePeriod(days = days)),
            daysLeft = days,
            paidIqd = plan.priceIqd,
            transactionId = "KHAZENA-${Random.nextInt(10_000, 99_999)}-${Random.nextInt(1_000, 9_999)}",
            paidAt = now,
            shared = null,
        )
        return demo.demoResult(membership) { membership }.onSuccess { activate(it, DemoActivePlan(plan.name, days)) }
    }

    override suspend fun createInvoice(planId: String): Result<Invoice, DataError> {
        val plan = Plans.firstOrNull { it.id == planId } ?: return Result.Error(DataError.Network.NOT_FOUND)
        val today = today()
        val invoice = Invoice(
            number = "KZ-${today.year % 100}${(today.month.ordinal + 1).toString().padStart(2, '0')}-${Random.nextInt(1_000, 9_999)}",
            issuedOn = today,
            payWithinHours = 24,
            billedTo = MEMBER_NAME,
            maskedPhone = "0750 *** 4821",
            plan = plan,
            startsOn = today,
            endsOn = today.plus(DatePeriod(months = plan.months)),
            feesIqd = 0,
        )
        return demo.demoResult(invoice) { invoice }.onSuccess { drafts[it.number] = it }
    }

    override suspend fun submitInvoice(invoiceNumber: String): EmptyResult<DataError> {
        val invoice = drafts[invoiceNumber] ?: return Result.Error(DataError.Network.NOT_FOUND)
        return demo.demoResult(Unit) { }.onSuccess { pending = invoice }
    }

    override suspend fun getPendingInvoice(): Result<PendingInvoice, DataError> {
        val invoice = pending ?: return Result.Error(DataError.Network.NOT_FOUND)
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val support = SupportLine(
            phone = "+964 750 123 4000",
            hours = LocalizedText("شەممە–پێنجشەممە، ٩ی بەیانی – ٩ی شەو", "Sat–Thu, 9 AM – 9 PM", "السبت–الخميس، 9 ص – 9 م"),
            isOpenNow = now.date.dayOfWeek != DayOfWeek.FRIDAY && now.hour in 9 until 21,
        )
        return Result.Success(PendingInvoice(invoice, support))
    }

    override suspend fun findInvite(code: String): Result<SharedPlanInvite, DataError> {
        val invite = invite()
        val result = demo.demoResult(invite) { invite }
        return if (result is Result.Success && code.trim().uppercase() != INVITE_CODE) Result.Error(DataError.Network.NOT_FOUND) else result
    }

    override suspend fun joinSharedPlan(code: String): Result<ActiveMembership, DataError> {
        if (code.trim().uppercase() != INVITE_CODE) return Result.Error(DataError.Network.NOT_FOUND)
        val invite = invite()
        val membership = ActiveMembership(
            memberName = MEMBER_NAME,
            memberId = MEMBER_ID,
            plan = SharedPlanName,
            validUntil = invite.endsOn,
            daysLeft = invite.daysLeft,
            paidIqd = null,
            transactionId = null,
            paidAt = null,
            shared = SharedSeat(invite.ownerName, invite.code, seatsUsed = invite.seats, seats = invite.seats),
        )
        return demo.demoResult(membership) { membership }.onSuccess { activate(it, DemoActivePlan(SharedPlanName, invite.daysLeft, sharedBy = invite.ownerName)) }
    }

    override suspend fun getMembership(): Result<ActiveMembership?, DataError> {
        lastActivation?.let { return Result.Success(it) }
        val today = today()
        val days = 345
        val current = ActiveMembership(MEMBER_NAME, MEMBER_ID, OneYear, today.plus(DatePeriod(days = days)), days, null, null, null, null)
        return demo.demoResult<ActiveMembership?>(null) { current }
    }

    private fun activate(membership: ActiveMembership, plan: DemoActivePlan) {
        lastActivation = membership
        ledger.activate(plan)
    }

    private fun invite(): SharedPlanInvite {
        val days = 345
        return SharedPlanInvite(
            code = INVITE_CODE,
            ownerName = "Rozh Ahmed",
            plan = OneYear,
            endsOn = today().plus(DatePeriod(days = days)),
            daysLeft = days,
            memberNames = listOf("Rozh Ahmed", "Sara Dlshad"),
            seats = 2,
        )
    }

    private fun today(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
}

private const val MEMBER_NAME = "Bandy Kamal"
private const val MEMBER_ID = "KZ-4821-0937"
private const val INVITE_CODE = "ROZH-7Q42"

private val OneYear = LocalizedText("پریمیۆمی ساڵانە", "1-Year Premium", "بريميوم سنوي")
private val SharedPlanName = LocalizedText("پریمیۆمی هاوبەش", "Shared Premium", "بريميوم مشترك")

private val Plans = listOf(
    MembershipPlan(
        id = "year",
        name = OneYear,
        tagline = LocalizedText("١٢ مانگ · باشترین بۆ بەردەوامەکان", "12 months access · best for regulars", "12 شهراً · الأفضل للزبائن الدائمين"),
        months = 12,
        priceIqd = 75_000,
        originalPriceIqd = 150_000,
        isBestValue = true,
    ),
    MembershipPlan(
        id = "half",
        name = LocalizedText("پریمیۆمی ٦ مانگ", "6-Month Premium", "بريميوم 6 أشهر"),
        tagline = LocalizedText("٦ مانگ دەستگەیشتن", "6 months access", "6 أشهر"),
        months = 6,
        priceIqd = 45_000,
        originalPriceIqd = 60_000,
        isBestValue = false,
    ),
)
