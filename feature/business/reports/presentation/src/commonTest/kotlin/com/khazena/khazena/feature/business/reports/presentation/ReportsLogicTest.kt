package com.khazena.khazena.feature.business.reports.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate

class ReportsLogicTest {
    private fun d(month: Int, day: Int) = LocalDate(2026, month, day)

    @Test
    fun tappingPicksStartThenEnd() {
        val picked = RangePick(d(10, 5), d(10, 18), RangeEnd.Start).tap(d(10, 8))
        assertEquals(RangePick(d(10, 8), d(10, 18), RangeEnd.End), picked)
        assertEquals(RangePick(d(10, 8), d(10, 20), RangeEnd.Start), picked.tap(d(10, 20)))
    }

    @Test
    fun tappingOutsideTheRangeKeepsItInOrder() {
        assertEquals(RangePick(d(10, 25), d(10, 25), RangeEnd.End), RangePick(d(10, 5), d(10, 18), RangeEnd.Start).tap(d(10, 25)))
        assertEquals(RangePick(d(10, 2), d(10, 5), RangeEnd.End), RangePick(d(10, 5), d(10, 18), RangeEnd.End).tap(d(10, 2)))
    }

    @Test
    fun calendarWeeksStartOnSaturday() {
        // 1 Oct 2026 is a Thursday: five blanks (Sa Su Mo Tu We) before it, as on B04e.
        val cells = monthCells(d(10, 1))
        assertEquals(5, cells.takeWhile { it == null }.size)
        assertEquals(5 + 31, cells.size)
    }

    @Test
    fun compactAmounts() {
        assertEquals("9.8M", formatCompact(9_800_000))
        assertEquals("3M", formatCompact(3_000_000))
        assertEquals("312K", formatCompact(312_000))
        assertEquals("9,800", formatCompact(9_800))
    }

    @Test
    fun trendShapeIsAlwaysEightPointsScaledToFit() {
        val hours = listOf(2, 4, 9, 3).trendShape()
        val month = List(31) { it }.trendShape()
        assertEquals(8, hours.size)
        assertEquals(8, month.size)
        assertEquals(0f, month.first())
        assertEquals(1f, month.last())
        assertEquals(List(8) { 0.5f }, listOf(5, 5, 5).trendShape())
    }

    @Test
    fun previousTotalIsWorkedBackFromTheChange() {
        assertEquals(100L, previousOf(150, 50))
        assertEquals(200L, previousOf(100, -50))
        assertEquals(0L, previousOf(0, -100))
    }

    @Test
    fun discountsAreJudgedByTheirShareOfBills() {
        fun report(bills: Long, billsChange: Int, discounts: Long, discountsChange: Int) =
            previewReport.copy(billsIqd = bills, billsChangePercent = billsChange, discountsIqd = discounts, discountsChangePercent = discountsChange)
        // Both up 25%: same share, so plain even though discounts rose.
        assertEquals(0, discountShareTone(report(1_250, 25, 375, 25)))
        // Bills up 25%, discounts flat: a smaller share went to discounts.
        assertEquals(1, discountShareTone(report(1_000, 25, 300, 0)))
        // Bills flat, discounts up 20%: a bigger share went to discounts.
        assertEquals(-1, discountShareTone(report(1_000, 0, 250, 20)))
    }
}
