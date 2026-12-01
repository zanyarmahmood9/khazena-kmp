package com.khazena.khazena.feature.profile.data

import com.khazena.khazena.feature.profile.domain.InviteRepository
import com.khazena.khazena.feature.profile.domain.ProfileRepository
import com.khazena.khazena.feature.profile.domain.SavedPlacesRepository
import com.khazena.khazena.feature.profile.domain.SupportRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val profileDataModule = module {
    singleOf(::FakeProfileRepository) bind ProfileRepository::class
    singleOf(::FakeSupportRepository) bind SupportRepository::class
    singleOf(::FakeInviteRepository) bind InviteRepository::class
    singleOf(::FakeSavedPlacesRepository) bind SavedPlacesRepository::class
}
