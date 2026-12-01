package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.core.domain.demo.DemoDataMode
import com.khazena.khazena.core.domain.language.AppLanguage
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.profile.domain.UserProfile
import kotlinx.datetime.LocalDate

data class ProfileState(
    val profile: ContentState<UserProfile?> = ContentState(),
    val today: LocalDate = LocalDate(1970, 1, 1),
    val language: AppLanguage? = null,
    val pickedLanguage: AppLanguage? = null,
    val isLanguageSheetOpen: Boolean = false,
    val demoMode: DemoDataMode = DemoDataMode.Normal,
    val notificationsEnabled: Boolean = true,
    val isSignedIn: Boolean = true,
    val inviteSeatsLeft: Int = 0,
)
