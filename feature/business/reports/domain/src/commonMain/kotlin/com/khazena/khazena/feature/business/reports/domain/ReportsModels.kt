package com.khazena.khazena.feature.business.reports.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

enum class ReportPeriod { Today, Week, Month, Year, Custom }

/** Both ends included. */
data class DateRange(val start: LocalDate, val end: LocalDate) {
    val days: Int get() = (end.toEpochDays() - start.toEpochDays()).toInt() + 1
}

/** What one chart bar counts: an hour (today), a day (week, month, short custom), a week (long custom) or a month (year). */
enum class ChartUnit { Hour, Day, Week, Month }

data class ReportQuery(val period: ReportPeriod, val range: DateRange) {
    val unit: ChartUnit get() = when {
        period == ReportPeriod.Today -> ChartUnit.Hour
        period == ReportPeriod.Year -> ChartUnit.Month
        range.days > MAX_DAY_BARS -> ChartUnit.Week
        else -> ChartUnit.Day
    }

    /**
     * What "vs last period" compares with: the same stretch one period back, so a part-finished period is never set
     * against a whole one (1–10 Dec against 1–10 Nov, this year so far against the same days last year). Month ends
     * clamp: 1–31 Mar compares with 1–28 Feb. Today compares with yesterday, a custom range with the same length before.
     */
    val previousRange: DateRange get() = when (period) {
        ReportPeriod.Week -> DateRange(range.start.minus(DatePeriod(days = 7)), range.end.minus(DatePeriod(days = 7)))
        ReportPeriod.Month -> DateRange(range.start.minus(DatePeriod(months = 1)), range.end.minus(DatePeriod(months = 1)))
        ReportPeriod.Year -> DateRange(range.start.minus(DatePeriod(years = 1)), range.end.minus(DatePeriod(years = 1)))
        ReportPeriod.Today, ReportPeriod.Custom -> range.previous()
    }

    companion object {
        private const val MAX_DAY_BARS = 31

        /** The B04a periods run up to [today]; a week starts on Saturday, as Iraqi calendars do. */
        fun of(period: ReportPeriod, today: LocalDate, custom: DateRange? = null): ReportQuery = ReportQuery(
            period,
            when (period) {
                ReportPeriod.Today -> DateRange(today, today)
                ReportPeriod.Week -> DateRange(today.minus(DatePeriod(days = (today.dayOfWeek.ordinal + 2) % 7)), today)
                ReportPeriod.Month -> DateRange(LocalDate(today.year, today.month, 1), today)
                ReportPeriod.Year -> DateRange(LocalDate(today.year, 1, 1), today)
                ReportPeriod.Custom -> custom ?: DateRange(today.minus(DatePeriod(days = 13)), today)
            },
        )
    }
}

/** The same length of time just before [range], for "vs last period". */
fun DateRange.previous(): DateRange = DateRange(start.minus(DatePeriod(days = days)), start.minus(DatePeriod(days = 1)))

data class ServiceSales(
    val id: String,
    val name: LocalizedText,
    val photoKey: String?,
    val sold: Int,
    /** Sold in the period compared with (see [ReportQuery.previousRange]). */
    val previousSold: Int = 0,
    val priceIqd: Long = 0,
)

data class ReportReview(
    val id: String,
    val author: String,
    val initials: String,
    val rating: Int,
    val text: LocalizedText,
    val daysAgo: Int,
)

data class PriceReport(
    val id: String,
    val serviceId: String,
    val serviceName: LocalizedText,
    val appPriceIqd: Long,
    val counterPriceIqd: Long,
    val receiptCode: String,
    val visitedOn: LocalDate,
    val visitedTime: String,
    val reportedDaysAgo: Int,
    val note: LocalizedText,
)

data class StoreReport(
    val query: ReportQuery,
    /** One count per bar, oldest first; the last bar is "so far" when the range ends today. */
    val visits: List<Int>,
    val visitsChangePercent: Int,
    val firstTimeMembers: Int,
    val billsIqd: Long,
    val billsChangePercent: Int,
    val discountsIqd: Long,
    val discountsChangePercent: Int,
    val savedBy: Int,
    val newSaves: Int,
    val topServices: List<ServiceSales>,
    val rating: Double,
    val previousRating: Double,
    val reviewCount: Int,
    val newReviews: Int,
    /** 5 stars, 4 stars, 3 or less. */
    val ratingBreakdown: List<Int>,
    val openPriceReports: List<PriceReport>,
    val cameBackPercent: Int,
    val previousCameBackPercent: Int,
) {
    val totalVisits: Int get() = visits.sum()
    val returningMembers: Int get() = totalVisits - firstTimeMembers
}

data class ReportPage(val storeName: LocalizedText, val report: StoreReport?)

data class StoreReviews(
    val rating: Double,
    val newThisMonth: Int,
    /** 5 stars, 4 stars, 3 or less. */
    val breakdown: List<Int>,
    val reviews: List<ReportReview>,
) {
    val total: Int get() = breakdown.sum()
}

interface ReportsRepository {
    /** [ReportPage.report] stays null until the store's first member visit (B04d). */
    suspend fun getReport(query: ReportQuery): Result<ReportPage, DataError>
    suspend fun getReviews(): Result<StoreReviews, DataError>
    suspend fun getPriceReport(id: String): Result<PriceReport, DataError>
}
