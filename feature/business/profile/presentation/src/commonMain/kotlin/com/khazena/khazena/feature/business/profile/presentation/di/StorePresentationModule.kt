package com.khazena.khazena.feature.business.profile.presentation.di

import com.khazena.khazena.feature.business.profile.presentation.HoursViewModel
import com.khazena.khazena.feature.business.profile.presentation.OfferViewModel
import com.khazena.khazena.feature.business.profile.presentation.StoreDetailsViewModel
import com.khazena.khazena.feature.business.profile.presentation.StoreInfoViewModel
import com.khazena.khazena.feature.business.profile.presentation.StorePhotosViewModel
import com.khazena.khazena.feature.business.profile.presentation.StoreViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val storePresentationModule = module {
    viewModel { StoreViewModel(get(), get(), get(), get()) }
    viewModelOf(::StoreDetailsViewModel)
    viewModelOf(::StorePhotosViewModel)
    viewModelOf(::HoursViewModel)
    viewModelOf(::OfferViewModel)
    viewModelOf(::StoreInfoViewModel)
}
