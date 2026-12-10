package com.khazena.khazena.core.domain.city

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result

data class CityChoice(val id: String, val name: LocalizedText, val placeCount: Int, val isSelected: Boolean)

interface CityRepository {
    /** The picked city, or the launch city until the user picks one. */
    suspend fun currentCity(): LocalizedText

    /** Nothing is marked selected until the user picks a city. */
    suspend fun getCities(): Result<List<CityChoice>, DataError>

    suspend fun selectCity(id: String)

    // shortcut: no reverse geocoding yet, so "current location" means the launch city.
    suspend fun selectCurrentLocationCity()
}
