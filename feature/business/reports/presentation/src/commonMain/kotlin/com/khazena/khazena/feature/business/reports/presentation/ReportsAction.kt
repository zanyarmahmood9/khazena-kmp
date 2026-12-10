package com.khazena.khazena.feature.business.reports.presentation

import com.khazena.khazena.feature.business.reports.domain.DateRange
import com.khazena.khazena.feature.business.reports.domain.ReportPeriod

sealed interface ReportsAction {
    data object OnRetry : ReportsAction
    data object OnRefresh : ReportsAction
    data class OnPeriodSelect(val period: ReportPeriod) : ReportsAction
    data object OnCustomClick : ReportsAction
    data object OnCustomDismiss : ReportsAction
    data class OnCustomApply(val range: DateRange) : ReportsAction
    data object OnExportClick : ReportsAction
    data object OnSeeAllReviewsClick : ReportsAction
    data class OnPriceReportClick(val id: String) : ReportsAction
    data object OnScanMemberClick : ReportsAction
    data class OnKpiClick(val kpi: ReportKpi) : ReportsAction
    data object OnKpiDismiss : ReportsAction
    data class OnServiceClick(val id: String) : ReportsAction
    data object OnServiceDismiss : ReportsAction
    data class OnEditServiceClick(val id: String) : ReportsAction
}
