package com.khazena.khazena.feature.business.reports.domain

import kotlinx.datetime.minus
import kotlinx.datetime.DatePeriod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class ReportQueryTest {
    private val thursday = LocalDate(2026, 12, 10)

    @Test
    fun weekStartsOnTheLastSaturday() {
        assertEquals(DateRange(LocalDate(2026, 12, 5), thursday), ReportQuery.of(ReportPeriod.Week, thursday).range)
        val saturday = LocalDate(2026, 12, 5)
        assertEquals(DateRange(saturday, saturday), ReportQuery.of(ReportPeriod.Week, saturday).range)
    }

    @Test
    fun monthAndYearRunUpToToday() {
        assertEquals(DateRange(LocalDate(2026, 12, 1), thursday), ReportQuery.of(ReportPeriod.Month, thursday).range)
        assertEquals(DateRange(LocalDate(2026, 1, 1), thursday), ReportQuery.of(ReportPeriod.Year, thursday).range)
    }

    @Test
    fun previousRangeIsTheSameLengthJustBefore() {
        val range = DateRange(LocalDate(2026, 10, 5), LocalDate(2026, 10, 18))
        assertEquals(14, range.days)
        assertEquals(DateRange(LocalDate(2026, 9, 21), LocalDate(2026, 10, 4)), range.previous())
    }

    @Test
    fun periodsCompareWithTheSameStretchOnePeriodBack() {
        assertEquals(DateRange(LocalDate(2026, 11, 1), LocalDate(2026, 11, 10)), ReportQuery.of(ReportPeriod.Month, thursday).previousRange)
        assertEquals(DateRange(LocalDate(2025, 1, 1), LocalDate(2025, 12, 10)), ReportQuery.of(ReportPeriod.Year, thursday).previousRange)
        val week = ReportQuery.of(ReportPeriod.Week, thursday)
        assertEquals(week.range.days, week.previousRange.days)
        assertEquals(week.range.start.minus(DatePeriod(days = 7)), week.previousRange.start)
        assertEquals(DateRange(LocalDate(2026, 12, 9), LocalDate(2026, 12, 9)), ReportQuery.of(ReportPeriod.Today, thursday).previousRange)
        val march = ReportQuery.of(ReportPeriod.Month, LocalDate(2027, 3, 31))
        assertEquals(DateRange(LocalDate(2027, 2, 1), LocalDate(2027, 2, 28)), march.previousRange)
    }
}
