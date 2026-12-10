package com.khazena.khazena.feature.business.reports.data

import com.khazena.khazena.core.data.demo.DemoCatalog
import com.khazena.khazena.core.data.demo.DemoReviewLedger
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.merchant.MerchantStage
import com.khazena.khazena.feature.business.reports.domain.ChartUnit
import com.khazena.khazena.feature.business.reports.domain.DateRange
import com.khazena.khazena.feature.business.reports.domain.PriceReport
import com.khazena.khazena.feature.business.reports.domain.ReportPage
import com.khazena.khazena.feature.business.reports.domain.ReportQuery
import com.khazena.khazena.feature.business.reports.domain.ReportReview
import com.khazena.khazena.feature.business.reports.domain.ReportsRepository
import com.khazena.khazena.feature.business.reports.domain.ServiceSales
import com.khazena.khazena.feature.business.reports.domain.StoreReport
import com.khazena.khazena.feature.business.reports.domain.StoreReviews
import com.khazena.khazena.feature.business.reports.domain.previous
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class FakeReportsRepository(
    private val demo: DemoDataSettings,
    private val merchant: MerchantRepository,
    private val ledger: DemoReviewLedger,
    private val now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ReportsRepository {

    override suspend fun getReport(query: ReportQuery): Result<ReportPage, DataError> {
        val name = DemoCatalog.merchants.first().name
        return demo.demoResult(empty = ReportPage(name, null)) {
            ReportPage(name, if (merchant.stage.value == MerchantStage.Live) report(query) else null)
        }
    }

    override suspend fun getReviews(): Result<StoreReviews, DataError> = demo.demoResult(empty = StoreReviews(0.0, 0, listOf(0, 0, 0), emptyList())) {
        StoreReviews(RATING, NEW_REVIEWS_THIS_MONTH + submitted().size, breakdown(), submitted() + reviews)
    }

    private fun breakdown() = listOf(92, 25, 9).mapIndexed { bucket, count -> count + submitted().count { starsBucket(it.rating) == bucket } }

    override suspend fun getPriceReport(id: String): Result<PriceReport, DataError> = demo.demoResult(empty = priceReport()) { priceReport() }

    private fun submitted() = ledger.forStore(STORE_ID).mapIndexed { index, review ->
        ReportReview("mine-$index", review.author, review.initials, review.rating, LocalizedText(review.text, review.text, review.text), 0)
    }

    private fun report(query: ReportQuery): StoreReport {
        val range = query.range
        val visits = bars(query)
        val total = visits.sum()
        val before = query.previousRange
        // Like for like: when the period runs up to now, the matching last day counts only up to the same time.
        val soFar = if (range.end == now().date) dayFraction() else 1.0
        val previous = (0 until before.days).sumOf { offset ->
            val day = fullDay(before.start.plus(DatePeriod(days = offset)))
            if (offset == before.days - 1) (day * soFar).roundToInt() else day
        }
        val change = percentChange(total, previous)
        val bills = total * averageBill(range)
        val billsBefore = previous * averageBill(before)
        // The member offer's cost as a share of bills drifts a little from period to period, as real ones do.
        val discounts = bills * discountShare(range) / 100
        val discountsBefore = billsBefore * discountShare(before) / 100
        val share = range.days / 30.0
        val ratings = breakdown()
        return StoreReport(
            query = query,
            visits = visits,
            visitsChangePercent = change,
            firstTimeMembers = (total * 0.23).roundToInt(),
            billsIqd = bills,
            billsChangePercent = percentChange(bills.toDouble(), billsBefore.toDouble()),
            discountsIqd = discounts,
            discountsChangePercent = percentChange(discounts.toDouble(), discountsBefore.toDouble()),
            savedBy = SAVED_BY,
            newSaves = (14 * share).roundToInt().coerceIn(1, SAVED_BY),
            topServices = topServices.map { (service, perVisit) ->
                service.copy(sold = (total * perVisit).roundToInt(), previousSold = (previous * perVisit).roundToInt())
            }.filter { it.sold > 0 },
            rating = RATING,
            previousRating = 4.6,
            reviewCount = ratings.sum(),
            newReviews = (NEW_REVIEWS_THIS_MONTH * share).roundToInt().coerceIn(1, ratings.sum()) + submitted().size,
            ratingBreakdown = ratings,
            openPriceReports = listOf(priceReport()),
            cameBackPercent = 62,
            previousCameBackPercent = 55,
        )
    }

    private fun bars(query: ReportQuery): List<Int> {
        val range = query.range
        val days = (0 until range.days).map { range.start.plus(DatePeriod(days = it)) }
        return when (query.unit) {
            ChartUnit.Hour -> {
                // Open 11 AM to 11 PM; today's bars stop at the current hour, which is still filling.
                val live = range.end == now().date
                val lastHour = if (live) now().hour.coerceIn(OPENS, CLOSES - 1) else CLOSES - 1
                val day = fullDay(range.start)
                (OPENS..lastHour).map { hour -> (day * hourShare(hour) / totalShare * (if (live) hourDone(hour) else 1.0)).roundToInt() }
            }
            ChartUnit.Day -> days.map(::dayVisits)
            ChartUnit.Week -> days.chunked(7).map { week -> week.sumOf(::dayVisits) }
            ChartUnit.Month -> days.groupBy { it.month }.values.map { month -> month.sumOf(::dayVisits) }
        }
    }

    // The same day always has the same count, so ranges and their previous ranges stay consistent; today is "so far".
    private fun dayVisits(date: LocalDate): Int {
        val today = now().date
        if (date > today) return 0
        return if (date == today) (fullDay(date) * dayFraction()).roundToInt() else fullDay(date)
    }

    private fun fullDay(date: LocalDate): Int {
        val seed = ((date.toEpochDays() * 37) % 23).toInt().let { if (it < 0) it + 23 else it }
        val weekend = if (date.dayOfWeek == DayOfWeek.THURSDAY || date.dayOfWeek == DayOfWeek.FRIDAY) 12 else 0
        val growth = ((date.toEpochDays() - GROWTH_FROM) / 30).toInt().coerceIn(0, 10)
        return 18 + seed + weekend + growth
    }

    // How much of an hour has gone by now: past hours whole, the current one in part, later ones not at all.
    private fun hourDone(hour: Int): Double = when {
        hour < now().hour -> 1.0
        hour == now().hour -> now().minute / 60.0
        else -> 0.0
    }

    // The share of a day's visits in by now, following the lunch and dinner rushes rather than the clock.
    private fun dayFraction(): Double = (OPENS until CLOSES).sumOf { hourShare(it) * hourDone(it) } / totalShare

    // 21,400–26,200 IQD a visit depending on the range, so bills move apart from visits (bigger orders, quieter weeks).
    private fun averageBill(range: DateRange): Long =
        AVERAGE_BILL_IQD + 400L * (((range.start.toEpochDays() * 11 + range.days * 5) % 13).let { if (it < 0) it + 13 else it } - 6)

    // 27–33% depending on the range, the same every time for the same range.
    private fun discountShare(range: DateRange): Long = 27L + ((range.start.toEpochDays() * 13 + range.days * 7) % 7).let { if (it < 0) it + 7 else it }

    private val totalShare = (OPENS until CLOSES).sumOf(::hourShare)

    private fun hourShare(hour: Int): Double = when (hour) {
        in 12..14 -> 0.12
        in 19..21 -> 0.14
        else -> 0.05
    }

    private fun priceReport(): PriceReport {
        val today = now().date
        return PriceReport(
            id = PRICE_REPORT_ID,
            serviceId = "kebab-platter",
            serviceName = LocalizedText("پلێتی کەبابی مریشک", "Chicken Kebab Platter", "طبق كباب دجاج"),
            appPriceIqd = 12_000,
            counterPriceIqd = 15_000,
            receiptCode = "KZ-R-0417",
            visitedOn = today.minus(DatePeriod(days = 3)),
            visitedTime = "7:42 PM",
            reportedDaysAgo = 2,
            note = LocalizedText(
                "«پلێتی کەبابی مریشک لە کاونتەر ١٥،٠٠٠ بوو، بەڵام ئەپەکە ١٢،٠٠٠ پیشان دەدات.»",
                "“The Chicken Kebab Platter was 15,000 at the counter, but the app shows 12,000.”",
                "«كان طبق كباب الدجاج ١٥٬٠٠٠ عند الكاشير، لكن التطبيق يعرض ١٢٬٠٠٠.»",
            ),
        )
    }

    private companion object {
        const val STORE_ID = "azmar"
        const val PRICE_REPORT_ID = "pr-1"
        const val OPENS = 11
        const val CLOSES = 23
        const val AVERAGE_BILL_IQD = 23_800L
        const val SAVED_BY = 86
        const val RATING = 4.8
        const val NEW_REVIEWS_THIS_MONTH = 12
        val GROWTH_FROM = LocalDate(2026, 1, 1).toEpochDays()

        fun percentChange(now: Int, before: Int) = if (before == 0) 0 else ((now - before) * 100.0 / before).roundToInt()
        fun percentChange(now: Double, before: Double) = if (before == 0.0) 0 else ((now - before) * 100 / before).roundToInt()
        fun starsBucket(rating: Int) = when (rating) {
            5 -> 0
            4 -> 1
            else -> 2
        }

        // Sold per member visit, as on B04a (46 of 412 visits ordered the platter).
        val topServices = listOf(
            ServiceSales("kebab-platter", LocalizedText("پلێتی کەبابی مریشک", "Chicken Kebab Platter", "طبق كباب دجاج"), "dish_kebab_platter", 0, priceIqd = 12_000) to 0.112,
            ServiceSales("mixed-grill", LocalizedText("گرێڵی تێکەڵ بۆ دوو کەس", "Mixed Grill for Two", "مشاوي مشكلة لشخصين"), "dish_mixed_grill", 0, priceIqd = 30_000) to 0.075,
            ServiceSales("lentil-soup", LocalizedText("شۆربای نیسکی سوور", "Red Lentil Soup", "شوربة عدس أحمر"), "dish_lentil_soup", 0, priceIqd = 4_000) to 0.068,
            ServiceSales("ayran", LocalizedText("دۆی تازە", "Fresh Ayran", "لبن عيران طازج"), null, 0, priceIqd = 1_500) to 0.058,
            ServiceSales("kunafa", LocalizedText("کونافە بە فستق", "Kunafa with Pistachio", "كنافة بالفستق"), "dish_kunafa", 0, priceIqd = 8_000) to 0.046,
        )

        val reviews = listOf(
            ReportReview(
                "r1", "Lana K.", "LK", 5,
                LocalizedText(
                    "کەبابێکی زۆر خۆش و ٣٠٪ ڕاستەوخۆ لە کاونتەر لابرا. ستافەکە خێرا بوون.",
                    "Great kebab and the 30% came off straight away at the counter. Staff were quick.",
                    "كباب رائع وخُصمت الـ٣٠٪ فوراً عند الكاشير. الموظفون كانوا سريعين.",
                ),
                2,
            ),
            ReportReview(
                "r2", "Hiwa M.", "HM", 4,
                LocalizedText(
                    "خواردنی باش، شەوی هەینی کەمێک قەرەباڵغ بوو بۆیە چاوەڕێی مێزمان کرد.",
                    "Good food, a bit busy on Friday night so we waited for a table.",
                    "طعام جيد، كان مزدحماً قليلاً ليلة الجمعة فانتظرنا طاولة.",
                ),
                4,
            ),
            ReportReview(
                "r3", "Sara D.", "SD", 3,
                LocalizedText(
                    "خواردنەکە باش بوو بەڵام شۆربەکە سارد گەیشت.",
                    "Food was fine but the soup was cold when it arrived.",
                    "الطعام كان جيداً لكن الشوربة وصلت باردة.",
                ),
                7,
            ),
            ReportReview(
                "r4", "Dara S.", "DS", 5,
                LocalizedText(
                    "گرێڵی تێکەڵ بۆ دوو کەس زۆر زیاد بوو. دووبارە دێینەوە.",
                    "The mixed grill for two was more than enough. We'll be back.",
                    "المشاوي المشكلة لشخصين كانت أكثر من كافية. سنعود.",
                ),
                9,
            ),
            ReportReview(
                "r5", "Shilan K.", "SK", 5,
                LocalizedText(
                    "کونافەکە نایاب بوو و داشکانەکە بێ کێشە کرا.",
                    "The kunafa was lovely and the discount went through with no fuss.",
                    "الكنافة كانت رائعة والخصم تم بلا أي مشكلة.",
                ),
                12,
            ),
            ReportReview(
                "r6", "Rozh A.", "RA", 4,
                LocalizedText(
                    "شوێنێکی خۆش، بەڵام پارکینگ کەمە.",
                    "Nice place, but parking is tight.",
                    "مكان لطيف، لكن المواقف قليلة.",
                ),
                15,
            ),
        )
    }
}
