package com.khazena.khazena.feature.business.profile.domain

import com.khazena.khazena.core.domain.PhotoCrop
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

enum class CategoryGroup { FoodAndDrink, OtherPlaces }

enum class StoreCategory(val group: CategoryGroup) {
    GrillKebab(CategoryGroup.FoodAndDrink),
    Restaurant(CategoryGroup.FoodAndDrink),
    Cafe(CategoryGroup.FoodAndDrink),
    Bakery(CategoryGroup.FoodAndDrink),
    FastFood(CategoryGroup.FoodAndDrink),
    Pizza(CategoryGroup.FoodAndDrink),
    BeautySalon(CategoryGroup.OtherPlaces),
    GymFitness(CategoryGroup.OtherPlaces),
}

/** What the merchant can edit on B05b; name and category changes wait for Khazena's check. */
data class StoreDetails(
    val name: String,
    val category: StoreCategory,
    val about: String,
    val phone: String,
    val instagram: String,
    val facebook: String,
    val tiktok: String,
)

/** Closed when [opens] is null. [closes] before [opens] runs past midnight. */
data class DayHours(val day: DayOfWeek, val opens: LocalTime?, val closes: LocalTime?)

enum class OfferKind { Percent, Fixed }

/** [serviceIds] null means every item. [value] is a percent or an IQD amount, by [kind]. */
data class StoreOffer(
    val kind: OfferKind,
    val value: Int,
    val serviceIds: Set<String>? = null,
    val minimumBillIqd: Long? = null,
)

data class BusinessDocument(val id: String, val name: LocalizedText, val expiresOn: LocalDate, val verified: Boolean)

data class MerchantAgreement(val version: String, val signedOn: LocalDate, val signedBy: String, val pages: Int)

data class StoreProfile(
    val details: StoreDetails,
    val initials: String,
    val city: LocalizedText,
    val coverPhotoKey: String?,
    val logoPhotoKey: String?,
    val rating: Double,
    val reviews: Int,
    val savedYou: Int,
    val partnerSince: LocalDate,
    val address: LocalizedText,
    val hours: List<DayHours>,
    val offer: StoreOffer,
    val pendingOffer: StoreOffer?,
    val verifiedOn: LocalDate,
    val documents: List<BusinessDocument>,
    val agreement: MerchantAgreement,
    val ownerFirstName: String,
    // The uncropped photo the cover was cut from and where, so it can be adjusted again; null while the cover is uncropped.
    val coverOriginalKey: String? = null,
    val coverCrop: PhotoCrop? = null,
)

const val ABOUT_MAX = 160
const val PERCENT_MIN = 5
const val PERCENT_MAX = 70
const val FIXED_STEP_IQD = 250
const val FIXED_MIN_BILL_IQD = 20_000L

/** Fixed discounts are at most half the minimum bill (B05e·5), never below 20,000 IQD. */
fun minimumBillFor(fixedIqd: Int): Long = maxOf(FIXED_MIN_BILL_IQD, fixedIqd * 2L)

fun StoreOffer.discountOn(billIqd: Long): Long = when (kind) {
    OfferKind.Percent -> billIqd * value / 100
    OfferKind.Fixed -> if (billIqd >= (minimumBillIqd ?: 0)) minOf(value.toLong(), billIqd) else 0
}

interface StoreRepository {
    /** Emits after every save, so the Profile tab reloads. */
    val changes: Flow<Unit>
    suspend fun getProfile(): Result<StoreProfile?, DataError>
    suspend fun saveDetails(details: StoreDetails): EmptyResult<DataError>
    suspend fun savePhotos(coverKey: String?, coverOriginalKey: String?, coverCrop: PhotoCrop?, logoKey: String?): EmptyResult<DataError>
    suspend fun saveHours(hours: List<DayHours>): EmptyResult<DataError>
    suspend fun submitOffer(offer: StoreOffer): EmptyResult<DataError>
    suspend fun closeBusiness(): EmptyResult<DataError>
}
