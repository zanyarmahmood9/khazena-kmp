package com.khazena.khazena.feature.business.reports.presentation

import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.business.reports.domain.DateRange
import com.khazena.khazena.feature.business.reports.domain.ReportPeriod
import com.khazena.khazena.feature.business.reports.domain.ReportQuery
import com.khazena.khazena.feature.business.reports.domain.StoreReport
import kotlinx.datetime.LocalDate

data class ReportsState(
    val today: LocalDate,
    val period: ReportPeriod = ReportPeriod.Month,
    val customRange: DateRange? = null,
    val storeName: LocalizedText? = null,
    val content: ContentState<StoreReport> = ContentState(),
    /** A new period is loading over the last one's numbers. */
    val isSwitching: Boolean = false,
    val isPickingDates: Boolean = false,
    val openKpi: ReportKpi? = null,
    val openServiceId: String? = null,
) {
    val query: ReportQuery get() = ReportQuery.of(period, today, customRange)
}
