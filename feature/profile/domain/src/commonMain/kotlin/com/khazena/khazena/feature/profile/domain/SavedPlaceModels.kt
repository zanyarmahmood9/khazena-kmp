package com.khazena.khazena.feature.profile.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result

data class PlaceCategory(val id: String, val name: LocalizedText)

/** A hearted place on Profile › Saved places (Figma 05f–05h). [mapX]/[mapY] place its pin on the drawn map, 0..1. */
data class SavedPlace(
    val id: String,
    val name: LocalizedText,
    val kind: LocalizedText,
    val category: PlaceCategory,
    val photoKey: String,
    val distanceKm: Double,
    val rating: Double,
    val discountPercent: Int,
    val isOpenNow: Boolean,
    /** "Opens 9 AM" on the photo while closed. */
    val opensAt: LocalizedText?,
    val street: LocalizedText,
    val latitude: Double,
    val longitude: Double,
    val mapX: Float,
    val mapY: Float,
)

interface SavedPlacesRepository {
    /** Details for these saved store ids; unknown ids are skipped. */
    suspend fun getPlaces(ids: Set<String>): Result<List<SavedPlace>, DataError>
}
