package com.khazena.khazena.feature.wallet.data

import com.khazena.khazena.core.data.demo.DemoMembershipLedger
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.wallet.domain.MonthlySaving
import com.khazena.khazena.feature.wallet.domain.OrderHistory
import com.khazena.khazena.feature.wallet.domain.VisitCategory
import com.khazena.khazena.feature.wallet.domain.PaymentReceipt
import com.khazena.khazena.feature.wallet.domain.ReceiptLine
import com.khazena.khazena.feature.wallet.domain.RenewalOffer
import com.khazena.khazena.feature.wallet.domain.Visit
import com.khazena.khazena.feature.wallet.domain.Wallet
import com.khazena.khazena.feature.wallet.domain.WalletMembership
import com.khazena.khazena.feature.wallet.domain.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

// shortcut: fixed demo wallet; the Empty demo mode stands in for an expired membership (Figma 04d), as on Scan Me.
// Supabase: membership row, visits with their receipt lines, and FIB payment records for the member.
class FakeWalletRepository(private val demo: DemoDataSettings, private val ledger: DemoMembershipLedger) : WalletRepository {

    override val membershipChanges: Flow<Unit> = ledger.plan.drop(1).map { }

    override suspend fun getWallet(): Result<Wallet, DataError> {
        // A plan bought or joined in this session wins over the demo mode.
        val active = ledger.plan.value ?: return demo.demoResult(ExpiredWallet) { ActiveWallet }
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val membership = WalletMembership("Bandy Kamal", "KZ-4821-0937", active.plan, today, today.plus(DatePeriod(days = active.days)), renewal = null)
        return demo.demoResult(ExpiredWallet.copy(membership = membership)) { ActiveWallet.copy(membership = membership) }
    }

    override suspend fun getVisit(id: String): Result<Visit, DataError> {
        val visit = (ActiveWallet.recentVisits + ExpiredWallet.recentVisits + OlderVisits).firstOrNull { it.id == id }
            ?: return Result.Error(DataError.Network.NOT_FOUND)
        return demo.demoResult(visit) { visit }
    }

    override suspend fun getOrderHistory(): Result<OrderHistory, DataError> =
        demo.demoResult(OrderHistory(0, 0, 0, emptyList())) {
            // Lifetime totals cover visits older than the list, as on the wallet.
            OrderHistory(ActiveWallet.visitCount, ActiveWallet.totalSavedIqd, spentIqd = 508_000, visits = ActiveWallet.recentVisits + OlderVisits)
        }

    override suspend fun getPayment(id: String): Result<PaymentReceipt, DataError> {
        val payment = Payments.firstOrNull { it.id == id } ?: return Result.Error(DataError.Network.NOT_FOUND)
        return demo.demoResult(payment) { payment }
    }
}

private fun t(ckb: String, en: String, ar: String) = LocalizedText(ckb, en, ar)
private fun line(ckb: String, en: String, ar: String, iqd: Long) = ReceiptLine(t(ckb, en, ar), iqd)

private val OneYear = t("پریمیۆمی ساڵانە", "1-Year Premium", "بريميوم سنوي")
private val SixMonth = t("٦ مانگ", "6-Month", "6 أشهر")
private val Cash = t("نەقد", "Cash", "نقداً")
private val Fib = t("FIB پارەدانی ڕاستەوخۆ", "FIB Direct Pay", "دفع FIB المباشر")

private fun visits(whens: List<Pair<LocalDate, LocalizedText>>) = listOf(
    Visit(
        "v_azmar", "azmar", t("ئازمەڕ گریل", "Azmar Grill", "أزمر غريل"), "photo_azmar", whens[0].first, whens[0].second, Food, t("٤ دانە", "4 items", "4 أصناف"),
        t("شەقامی سالم، سلێمانی", "Salim St, Sulaymaniyah", "شارع سالم، السليمانية"), 30,
        listOf(
            line("١× پلێتی کەبابی مریشک", "1× Chicken Kebab Platter", "1× طبق كباب دجاج", 18_000),
            line("١× شۆربای نیسک", "1× Lentil Soup", "1× شوربة عدس", 4_000),
            line("١× کونافە", "1× Kunafa", "1× كنافة", 5_000),
            line("٢× دۆ", "2× Ayran", "2× عيران", 3_000),
        ),
        Cash, "KZ-R-20261101-0417", "Hemn A.",
    ),
    Visit(
        "v_lavender", "lavender", t("لاڤێندەر بیوتی", "Lavender Beauty", "لافندر بيوتي"), "photo_lavender", whens[1].first, whens[1].second, Beauty, t("قژ و نینۆک", "Hair & nails", "شعر وأظافر"),
        t("شەقامی سالم، سلێمانی", "Salim St, Sulaymaniyah", "شارع سالم، السليمانية"), 30,
        listOf(
            line("١× قژبڕین و شێوەدان", "1× Cut & blow-dry", "1× قص وتصفيف", 25_000),
            line("١× نینۆک", "1× Gel nails", "1× أظافر جل", 15_000),
        ),
        Fib, "KZ-R-20261028-0233", "Shno K.",
    ),
    Visit(
        "v_naz", "naz", t("ناز کافێ", "Naz Café", "ناز كافيه"), "photo_naz", whens[2].first, whens[2].second, Food, t("٣ دانە", "3 items", "3 أصناف"),
        t("شەقامی سالم، سلێمانی", "Salim St, Sulaymaniyah", "شارع سالم، السليمانية"), 10,
        listOf(
            line("٢× لاتێ", "2× Latte", "2× لاتيه", 9_000),
            line("١× ساندویچی کەباب", "1× Kebab sandwich", "1× سندويش كباب", 6_000),
        ),
        Cash, "KZ-R-20261026-0118", "Aram D.",
    ),
    Visit(
        "v_goizha", "goizha", t("گۆیژە کار کەیر", "Goizha Car Care", "كويژة كار كير"), "photo_goizha", whens[3].first, whens[3].second, Automotive, t("شوشتنی تەواو", "Full wash", "غسيل كامل"),
        t("ڕاپەڕین، سلێمانی", "Raparin, Sulaymaniyah", "رابرين، السليمانية"), 20,
        listOf(line("١× شوشتنی تەواو", "1× Full wash & wax", "1× غسيل وتلميع كامل", 25_000)),
        Cash, "KZ-R-20261022-0091", "Karwan S.",
    ),
)

private val Food = VisitCategory("food", t("خواردن و کافێ", "Food & Cafes", "مطاعم ومقاهٍ"))
private val Beauty = VisitCategory("beauty", t("جوانی", "Beauty", "تجميل"))
private val Automotive = VisitCategory("automotive", t("ئۆتۆمبێل", "Automotive", "سيارات"))
private val Fitness = VisitCategory("fitness", t("وەرزش", "Fitness", "لياقة"))

// Older visits that only show on Order history (Figma 05d).
private val OlderVisits = listOf(
    Visit(
        "v_shirin", "shirin", t("شیرین هاولەر", "Sweet Hawler", "حلويات هولير"), "photo_shirin",
        LocalDate(2026, 10, 15), t("١٥ تشرینی یەکەم · ٥:٢٠ی ئێوارە", "Oct 15 · 5:20 PM", "15 تشرين الأول · 5:20 م"),
        Food, t("٢ دانە", "2 items", "صنفان"),
        t("سەرچنار، سلێمانی", "Sarchinar, Sulaymaniyah", "سرچنار، السليمانية"), 20,
        listOf(line("١× کێکی پەستە", "1× Pistachio cake", "1× كيكة فستق", 9_000), line("١× بەقلاوە", "1× Baklava box", "1× علبة بقلاوة", 6_000)),
        Cash, "KZ-R-20261015-0302", "Dilan H.",
    ),
    Visit(
        "v_iron", "iron", t("ئایرن جیم", "Iron Gym", "آيرن جيم"), "photo_iron",
        LocalDate(2026, 10, 3), t("٣ تشرینی یەکەم · ٧:٠٠ی بەیانی", "Oct 3 · 7:00 AM", "3 تشرين الأول · 7:00 ص"),
        Fitness, t("بەشداریی مانگانە", "Monthly pass", "اشتراك شهري"),
        t("بەختیاری، سلێمانی", "Bakhtiari, Sulaymaniyah", "بختياري، السليمانية"), 6,
        listOf(line("١× بەشداریی مانگانە", "1× Monthly pass", "1× اشتراك شهري", 50_000)),
        Fib, "KZ-R-20261003-0044", "Rebin O.",
    ),
)

private val Payments = listOf(
    PaymentReceipt(
        "p_year", t("ئەندامێتی پریمیۆمی ساڵانە", "1-Year Premium Membership", "عضوية بريميوم سنوية"), OneYear, LocalDate(2026, 10, 12),
        t("١٢ تشرینی یەکەم ٢٠٢٦ · ١١:٤٢ی بەیانی", "12 Oct 2026 · 11:42 AM", "12 تشرين الأول 2026 · 11:42 ص"),
        t("١٢ تشرینی یەکەم ٢٠٢٦ – ١٢ تشرینی یەکەم ٢٠٢٧", "12 Oct 2026 – 12 Oct 2027", "12 تشرين الأول 2026 – 12 تشرين الأول 2027"),
        autoRenewal = false, priceIqd = 150_000, offer = t("داشکاندنی دەستپێک · %٥٠", "Launch offer · 50% off", "عرض الإطلاق · خصم 50%"),
        chargedIqd = 75_000, method = Fib, reference = "#FIB-88213", transactionId = "FIB-88213-7741", invoiceNumber = "KZ-INV-2026-10-0932",
    ),
    PaymentReceipt(
        "p_half", t("ئەندامێتی ٦ مانگ", "6-Month Membership", "عضوية 6 أشهر"), SixMonth, LocalDate(2026, 4, 12),
        t("١٢ نیسان ٢٠٢٦ · ٩:١٠ی بەیانی", "12 Apr 2026 · 9:10 AM", "12 نيسان 2026 · 9:10 ص"),
        t("١٢ نیسان ٢٠٢٦ – ١٢ تشرینی یەکەم ٢٠٢٦", "12 Apr 2026 – 12 Oct 2026", "12 نيسان 2026 – 12 تشرين الأول 2026"),
        autoRenewal = false, priceIqd = 60_000, offer = t("%٢٥ داشکاندن", "25% off", "خصم 25%"),
        chargedIqd = 45_000, method = Fib, reference = "#FIB-61902", transactionId = "FIB-61902-1180", invoiceNumber = "KZ-INV-2026-04-0412",
    ),
)

private val Months = listOf(
    t("حوزەیران", "Jun", "حزيران") to 21_000L,
    t("تەممووز", "Jul", "تموز") to 26_500L,
    t("ئاب", "Aug", "آب") to 31_000L,
    t("ئەیلوول", "Sep", "أيلول") to 29_500L,
    t("تشرینی یەکەم", "Oct", "تشرين الأول") to 33_500L,
    t("تشرینی دووەم", "Nov", "تشرين الثاني") to 27_500L,
).map { (month, iqd) -> MonthlySaving(month, iqd) }

private val ActiveWallet = Wallet(
    membership = WalletMembership("Bandy Kamal", "KZ-4821-0937", OneYear, LocalDate(2026, 10, 12), LocalDate(2027, 10, 12), renewal = null),
    totalSavedIqd = 186_500,
    planPriceIqd = 75_000,
    monthlySavings = Months,
    visitCount = 23,
    placeCount = 11,
    averageDiscountPercent = 24,
    recentVisits = visits(
        listOf(
            LocalDate(2026, 11, 1) to t("ئەمڕۆ · ٢:١٤ی دوانیوەڕۆ", "Today · 2:14 PM", "اليوم · 2:14 م"),
            LocalDate(2026, 10, 28) to t("٢٨ تشرینی یەکەم · ٦:٤٠ی ئێوارە", "Oct 28 · 6:40 PM", "28 تشرين الأول · 6:40 م"),
            LocalDate(2026, 10, 26) to t("٢٦ تشرینی یەکەم · ١٠:٠٥ی بەیانی", "Oct 26 · 10:05 AM", "26 تشرين الأول · 10:05 ص"),
            LocalDate(2026, 10, 22) to t("٢٢ تشرینی یەکەم · ٤:٣٠ی ئێوارە", "Oct 22 · 4:30 PM", "22 تشرين الأول · 4:30 م"),
        ),
    ),
    payments = Payments,
)

private val ExpiredWallet = ActiveWallet.copy(
    membership = WalletMembership(
        "Bandy Kamal", "KZ-4821-0937", SixMonth, LocalDate(2026, 4, 12), LocalDate(2026, 10, 12),
        renewal = RenewalOffer(OneYear, 75_000, 50),
    ),
    totalSavedIqd = 153_000,
    planPriceIqd = 45_000,
    monthlySavings = Months.dropLast(1) + MonthlySaving(Months.last().month, 0),
    recentVisits = visits(
        listOf(
            LocalDate(2026, 10, 10) to t("١٠ تشرینی یەکەم · ٢:١٤ی دوانیوەڕۆ", "Oct 10 · 2:14 PM", "10 تشرين الأول · 2:14 م"),
            LocalDate(2026, 10, 6) to t("٦ تشرینی یەکەم · ٦:٤٠ی ئێوارە", "Oct 6 · 6:40 PM", "6 تشرين الأول · 6:40 م"),
            LocalDate(2026, 10, 2) to t("٢ تشرینی یەکەم · ١٠:٠٥ی بەیانی", "Oct 2 · 10:05 AM", "2 تشرين الأول · 10:05 ص"),
            LocalDate(2026, 9, 27) to t("٢٧ ئەیلوول · ٤:٣٠ی ئێوارە", "Sep 27 · 4:30 PM", "27 أيلول · 4:30 م"),
        ),
    ).map { it.copy(id = it.id + "_old") },
    payments = Payments.drop(1),
)
