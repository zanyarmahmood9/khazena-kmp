package com.khazena.khazena.feature.business.home.presentation

import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.business.home.domain.BusinessHome

enum class Daypart { Morning, Afternoon, Evening }

data class BusinessHomeState(
    val content: ContentState<BusinessHome> = ContentState(),
    val daypart: Daypart = Daypart.Morning,
    /** 0 is Monday, as kotlinx-datetime orders days. */
    val weekday: Int = 0,
    val unreadNotifications: Int = 0,
    val city: LocalizedText? = null,
    /** Non-null while the city sheet is open. */
    val cities: LoadState<List<CityChoice>>? = null,
)

internal fun daypartAt(hour: Int): Daypart = when (hour) {
    in 5..11 -> Daypart.Morning
    in 12..16 -> Daypart.Afternoon
    else -> Daypart.Evening
}
