package com.khazena.khazena.feature.onboarding.presentation.intro

import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.language.AppLanguage
import com.khazena.khazena.core.presentation.state.LoadState

data class IntroState(
    val page: Int = 0,
    val pageCount: Int = INTRO_PAGE_COUNT,
    val language: AppLanguage? = null,
    val pickedLanguage: AppLanguage? = null,
    val isLanguageSheetOpen: Boolean = false,
    /** Null while the city sheet is closed. */
    val cities: LoadState<List<CityChoice>>? = null,
)

sealed interface IntroAction {
    data class OnPageSettled(val page: Int) : IntroAction
    data object OnNextClick : IntroAction
    data object OnBackClick : IntroAction
    data object OnSkipClick : IntroAction
    data class OnLocationAnswered(val granted: Boolean) : IntroAction
    data object OnLanguageClick : IntroAction
    data class OnPickLanguage(val language: AppLanguage) : IntroAction
    data object OnApplyLanguage : IntroAction
    data object OnDismissLanguageSheet : IntroAction
    data class OnCityPick(val id: String) : IntroAction
    data class OnUseLocationAnswered(val granted: Boolean) : IntroAction
    data object OnCitySheetDismiss : IntroAction
}

sealed interface IntroEvent {
    data object Finished : IntroEvent
}

const val INTRO_PAGE_COUNT = 3
