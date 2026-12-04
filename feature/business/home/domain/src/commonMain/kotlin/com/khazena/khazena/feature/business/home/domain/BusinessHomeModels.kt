package com.khazena.khazena.feature.business.home.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.merchant.MerchantStage

enum class SetupStep { StoreDetails, OpeningHours, MemberOffer, Photos, ServiceList }

data class MemberOffer(val title: LocalizedText, val discountPercent: Int, val photoKey: String)

data class StoreVisit(
    val id: String,
    val memberName: String,
    val time: String,
    val discountPercent: Int,
    val billIqd: Long,
    val discountIqd: Long,
)

data class BusinessToday(
    val visitors: Int,
    val billsIqd: Long,
    val discountsIqd: Long,
    val firstVisits: Int,
    /** Null until a member rates a visit. */
    val rating: Double?,
)

data class BusinessHome(
    val storeName: LocalizedText,
    val photoKey: String,
    val stage: MerchantStage,
    val closesAt: String,
    val hours: LocalizedText,
    val setupDone: Set<SetupStep>,
    val today: BusinessToday,
    val offer: MemberOffer,
    val offerSeenThisWeek: Int,
    val savedBy: Int,
    val visits: List<StoreVisit>,
    val rating: Double,
    val newReviewsThisWeek: Int,
    val priceReports: Int,
    val services: Int,
    val photos: Int,
)

interface BusinessHomeRepository {
    suspend fun getHome(): Result<BusinessHome, DataError>
}
