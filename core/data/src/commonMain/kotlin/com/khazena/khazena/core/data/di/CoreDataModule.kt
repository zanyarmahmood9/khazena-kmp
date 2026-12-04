package com.khazena.khazena.core.data.di

import com.khazena.khazena.core.data.appstatus.FakeAppStatusRepository
import com.khazena.khazena.core.data.city.DataStoreCityRepository
import com.khazena.khazena.core.data.demo.DemoMembershipLedger
import com.khazena.khazena.core.data.demo.DemoReviewLedger
import com.khazena.khazena.core.data.demo.InMemoryDemoDataSettings
import com.khazena.khazena.core.data.language.DataStoreLanguageRepository
import com.khazena.khazena.core.data.merchant.FakeMerchantRepository
import com.khazena.khazena.core.data.notifications.DataStoreNotificationPreferences
import com.khazena.khazena.core.data.onboarding.DataStoreOnboardingRepository
import com.khazena.khazena.core.data.saved.InMemorySavedPlaces
import com.khazena.khazena.core.data.session.LocalSessionRepository
import com.khazena.khazena.core.domain.appstatus.AppStatusRepository
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.core.domain.language.LanguageRepository
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.domain.onboarding.OnboardingRepository
import com.khazena.khazena.core.domain.saved.SavedPlaces
import com.khazena.khazena.core.domain.session.SessionRepository
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

internal const val SYSTEM_LANGUAGE = "systemLanguage"

val coreDataModule = module {
    includes(platformDataModule)
    singleOf(::LocalSessionRepository) bind SessionRepository::class
    singleOf(::InMemoryDemoDataSettings) bind DemoDataSettings::class
    singleOf(::DemoReviewLedger)
    singleOf(::DemoMembershipLedger)
    singleOf(::InMemorySavedPlaces) bind SavedPlaces::class
    singleOf(::FakeAppStatusRepository) bind AppStatusRepository::class
    single<LanguageRepository> { DataStoreLanguageRepository(get(), get(named(SYSTEM_LANGUAGE))) }
    singleOf(::DataStoreOnboardingRepository) bind OnboardingRepository::class
    singleOf(::DataStoreNotificationPreferences) bind NotificationPreferences::class
    singleOf(::DataStoreCityRepository) bind CityRepository::class
    singleOf(::FakeMerchantRepository) bind MerchantRepository::class
}
