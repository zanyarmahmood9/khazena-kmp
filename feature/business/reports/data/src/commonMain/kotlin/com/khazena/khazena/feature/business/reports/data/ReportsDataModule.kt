package com.khazena.khazena.feature.business.reports.data

import com.khazena.khazena.feature.business.reports.domain.ReportsRepository
import org.koin.dsl.module

val reportsDataModule = module {
    single<ReportsRepository> { FakeReportsRepository(get(), get(), get()) }
}
