package com.khazena.khazena.feature.business.services.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow

/** The four swatches of Figma B03i, in order. */
enum class CategoryColour { Sun, Ember, Violet, Ink }

data class ServiceCategory(val id: String, val name: LocalizedText, val colour: CategoryColour)

data class Service(
    val id: String,
    val name: LocalizedText,
    val description: LocalizedText,
    val categoryId: String,
    val priceIqd: Long,
    val isVisible: Boolean = true,
    val isPopular: Boolean = false,
    val photoKeys: List<String> = emptyList(),
    val orderedThisMonth: Int = 0,
    val rating: Double? = null,
    val reviewCount: Int = 0,
)

data class ServiceMenu(
    val storeName: LocalizedText,
    val offerPercent: Int,
    val categories: List<ServiceCategory>,
    val services: List<Service>,
) {
    fun memberPrice(priceIqd: Long): Long = priceIqd * (100 - offerPercent) / 100
    fun countIn(categoryId: String): Int = services.count { it.categoryId == categoryId }
}

const val MAX_SERVICE_PHOTOS = 6

interface ServicesRepository {
    /** The live menu, so every screen shows an edit as soon as it is saved. */
    val menu: Flow<ServiceMenu>
    suspend fun getMenu(): Result<ServiceMenu, DataError>
    suspend fun saveService(service: Service): EmptyResult<DataError>
    suspend fun deleteService(id: String): EmptyResult<DataError>
    suspend fun setVisible(id: String, visible: Boolean): EmptyResult<DataError>
    suspend fun saveCategory(category: ServiceCategory): EmptyResult<DataError>
    /** Its services move to "Other" and stay on the menu (Figma B03i). */
    suspend fun deleteCategory(id: String): EmptyResult<DataError>
    suspend fun moveCategory(from: Int, to: Int): EmptyResult<DataError>
}
