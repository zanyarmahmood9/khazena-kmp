package com.khazena.khazena.feature.business.profile.data

import com.khazena.khazena.core.domain.PhotoCrop
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.feature.business.profile.domain.BusinessDocument
import com.khazena.khazena.feature.business.profile.domain.DayHours
import com.khazena.khazena.feature.business.profile.domain.MerchantAgreement
import com.khazena.khazena.feature.business.profile.domain.OfferKind
import com.khazena.khazena.feature.business.profile.domain.StoreCategory
import com.khazena.khazena.feature.business.profile.domain.StoreDetails
import com.khazena.khazena.feature.business.profile.domain.StoreOffer
import com.khazena.khazena.feature.business.profile.domain.StoreProfile
import com.khazena.khazena.feature.business.profile.domain.StoreRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

// shortcut: in memory, edits are lost on restart; swap for the Supabase stores table.
class FakeStoreRepository(
    private val demo: DemoDataSettings,
    private val merchant: MerchantRepository,
) : StoreRepository {

    private var profile = demoProfile
    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val changes: SharedFlow<Unit> = _changes

    override suspend fun getProfile(): Result<StoreProfile?, DataError> = demo.demoResult(empty = null) { profile }

    override suspend fun saveDetails(details: StoreDetails) = update { it.copy(details = details, initials = initialsOf(details.name)) }

    override suspend fun savePhotos(coverKey: String?, coverOriginalKey: String?, coverCrop: PhotoCrop?, logoKey: String?) =
        update { it.copy(coverPhotoKey = coverKey, coverOriginalKey = coverOriginalKey, coverCrop = coverCrop, logoPhotoKey = logoKey) }

    override suspend fun saveHours(hours: List<DayHours>) = update { it.copy(hours = hours) }

    // Offers wait for Khazena's check; members keep the current one until then.
    override suspend fun submitOffer(offer: StoreOffer) = update { it.copy(pendingOffer = offer.takeIf { o -> o != it.offer }) }

    override suspend fun closeBusiness(): EmptyResult<DataError> {
        val result = demo.demoResult(empty = Unit) {}
        if (result is Result.Error) return result
        merchant.closeStore()
        profile = demoProfile
        _changes.tryEmit(Unit)
        return Result.Success(Unit)
    }

    private suspend fun update(change: (StoreProfile) -> StoreProfile): EmptyResult<DataError> {
        val result = demo.demoResult(empty = Unit) {}
        if (result is Result.Error) return result
        profile = change(profile)
        _changes.tryEmit(Unit)
        return Result.Success(Unit)
    }

    private companion object {
        fun initialsOf(name: String) = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "?" }

        val noon = LocalTime(12, 0)
        val elevenPm = LocalTime(23, 0)

        val demoProfile = StoreProfile(
            details = StoreDetails(
                name = "Azmar Grill",
                category = StoreCategory.GrillKebab,
                about = "Charcoal-grilled kebabs, family platters and fresh bread from our own oven, since 2012.",
                phone = "0750 412 8890",
                instagram = "@azmargrill",
                facebook = "Azmar Grill",
                tiktok = "@azmargrill",
            ),
            initials = "AG",
            city = LocalizedText("سلێمانی", "Sulaymaniyah", "السليمانية"),
            coverPhotoKey = "photo_azmar",
            logoPhotoKey = "logo_azmar",
            rating = 4.8,
            reviews = 126,
            savedYou = 86,
            partnerSince = LocalDate(2026, 10, 1),
            address = LocalizedText(
                "شەقامی سالم، تەنیشت پارکی ئازادی، سلێمانی",
                "Salim Street, next to Azadi Park, Sulaymaniyah",
                "شارع سالم، بجانب منتزه آزادي، السليمانية",
            ),
            hours = listOf(
                DayHours(DayOfWeek.SATURDAY, noon, elevenPm),
                DayHours(DayOfWeek.SUNDAY, noon, elevenPm),
                DayHours(DayOfWeek.MONDAY, noon, elevenPm),
                DayHours(DayOfWeek.TUESDAY, noon, elevenPm),
                DayHours(DayOfWeek.WEDNESDAY, noon, elevenPm),
                DayHours(DayOfWeek.THURSDAY, noon, LocalTime(0, 0)),
                DayHours(DayOfWeek.FRIDAY, null, null),
            ),
            offer = StoreOffer(OfferKind.Percent, 30),
            pendingOffer = null,
            verifiedOn = LocalDate(2026, 10, 3),
            documents = listOf(
                BusinessDocument("licence", LocalizedText("مۆڵەتی بازرگانی", "Business licence", "الرخصة التجارية"), LocalDate(2027, 3, 14), verified = true),
            ),
            agreement = MerchantAgreement("1.2", LocalDate(2026, 10, 1), "Bandy Kamal", 12),
            ownerFirstName = "Bandy",
        )
    }
}
