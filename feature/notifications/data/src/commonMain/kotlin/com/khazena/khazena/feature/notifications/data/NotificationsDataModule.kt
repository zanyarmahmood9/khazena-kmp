package com.khazena.khazena.feature.notifications.data

import com.khazena.khazena.core.domain.notifications.UnreadNotifications
import com.khazena.khazena.feature.notifications.domain.NotificationsRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

val notificationsDataModule = module {
    singleOf(::FakeNotificationsRepository) binds arrayOf(NotificationsRepository::class, UnreadNotifications::class)
}
