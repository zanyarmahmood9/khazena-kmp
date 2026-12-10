package com.khazena.khazena.feature.business.profile.presentation

import com.khazena.khazena.core.domain.language.AppLanguage
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import kotlinx.datetime.LocalDateTime

data class StoreState(
    val content: ContentState<StoreProfile?> = ContentState(),
    val now: LocalDateTime? = null,
    val language: AppLanguage? = null,
    val pickedLanguage: AppLanguage? = null,
    val isLanguageSheetOpen: Boolean = false,
    val isLogOutSheetOpen: Boolean = false,
    val notificationsEnabled: Boolean = true,
)
