package com.khazena.khazena.feature.home.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result

interface HomeRepository {
    suspend fun getHomeFeed(): Result<HomeFeed, DataError>
    suspend fun getCategories(): Result<CategoryDirectory, DataError>
    suspend fun getCategory(id: String): Result<CategoryDetail, DataError>

    /** Cities Khazena covers, for the city sheet (Figma 07 · Choose city). */
    suspend fun getCities(): Result<List<CityChoice>, DataError>

    /** Switches the feed and directory to this city. */
    suspend fun selectCity(id: String)
}

data class CityChoice(val id: String, val name: LocalizedText, val placeCount: Int, val isSelected: Boolean)
