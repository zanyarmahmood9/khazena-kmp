package com.khazena.khazena.feature.profile.presentation.di

import com.khazena.khazena.feature.profile.presentation.DeleteAccountViewModel
import com.khazena.khazena.feature.profile.presentation.HelpViewModel
import com.khazena.khazena.feature.profile.presentation.InviteViewModel
import com.khazena.khazena.feature.profile.presentation.PersonalDetailsViewModel
import com.khazena.khazena.feature.profile.presentation.ProfileViewModel
import com.khazena.khazena.feature.profile.presentation.SavedPlacesViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val profilePresentationModule = module {
    viewModel { ProfileViewModel(get(), get(), get(), get(), get(), get()) }
    viewModelOf(::HelpViewModel)
    viewModelOf(::SavedPlacesViewModel)
    viewModel { InviteViewModel(get()) }
    viewModelOf(::PersonalDetailsViewModel)
    viewModel { DeleteAccountViewModel(get(), get()) }
}
