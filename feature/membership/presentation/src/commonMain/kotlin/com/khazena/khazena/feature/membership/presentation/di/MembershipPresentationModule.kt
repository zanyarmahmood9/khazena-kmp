package com.khazena.khazena.feature.membership.presentation.di

import com.khazena.khazena.feature.membership.presentation.ActivatedViewModel
import com.khazena.khazena.feature.membership.presentation.CallToPayViewModel
import com.khazena.khazena.feature.membership.presentation.InvoiceViewModel
import com.khazena.khazena.feature.membership.presentation.JoinPlanViewModel
import com.khazena.khazena.feature.membership.presentation.PlansViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val membershipPresentationModule = module {
    viewModelOf(::PlansViewModel)
    viewModelOf(::InvoiceViewModel)
    viewModelOf(::CallToPayViewModel)
    viewModelOf(::JoinPlanViewModel)
    viewModelOf(::ActivatedViewModel)
}
