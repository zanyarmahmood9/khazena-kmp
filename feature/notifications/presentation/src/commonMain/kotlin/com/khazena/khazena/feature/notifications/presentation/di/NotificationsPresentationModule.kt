package com.khazena.khazena.feature.notifications.presentation.di

import com.khazena.khazena.feature.notifications.presentation.NotificationsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val notificationsPresentationModule = module {
    viewModelOf(::NotificationsViewModel)
}
