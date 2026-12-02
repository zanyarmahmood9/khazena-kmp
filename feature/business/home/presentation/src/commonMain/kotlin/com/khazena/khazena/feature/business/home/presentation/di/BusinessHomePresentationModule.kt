package com.khazena.khazena.feature.business.home.presentation.di

import com.khazena.khazena.feature.business.home.presentation.BusinessHomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val businessHomePresentationModule = module {
    viewModel { BusinessHomeViewModel(get(), get(), get(), get()) }
}
