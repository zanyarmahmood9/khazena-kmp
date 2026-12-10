package com.khazena.khazena.feature.business.reports.presentation.di

import com.khazena.khazena.feature.business.reports.presentation.PriceReportViewModel
import com.khazena.khazena.feature.business.reports.presentation.ReportReviewsViewModel
import com.khazena.khazena.feature.business.reports.presentation.ReportsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val reportsPresentationModule = module {
    viewModel { ReportsViewModel(get()) }
    viewModelOf(::ReportReviewsViewModel)
    viewModelOf(::PriceReportViewModel)
}
