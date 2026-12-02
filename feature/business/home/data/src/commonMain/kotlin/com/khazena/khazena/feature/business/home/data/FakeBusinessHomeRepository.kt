package com.khazena.khazena.feature.business.home.data

import com.khazena.khazena.core.data.demo.DemoCatalog
import com.khazena.khazena.core.data.demo.DemoReviewLedger
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.merchant.MerchantStage
import com.khazena.khazena.feature.business.home.domain.BusinessHome
import com.khazena.khazena.feature.business.home.domain.BusinessHomeRepository
import com.khazena.khazena.feature.business.home.domain.BusinessToday
import com.khazena.khazena.feature.business.home.domain.MemberOffer
import com.khazena.khazena.feature.business.home.domain.SetupStep
import com.khazena.khazena.feature.business.home.domain.StoreVisit

class FakeBusinessHomeRepository(
    private val demo: DemoDataSettings,
    private val merchant: MerchantRepository,
    private val reviews: DemoReviewLedger,
) : BusinessHomeRepository {

    override suspend fun getHome(): Result<BusinessHome, DataError> {
        val stage = merchant.stage.value
        // Demo "empty" mode shows the first day, the only stage without visits.
        return demo.demoResult(empty = home(if (stage == MerchantStage.Live) MerchantStage.FirstDay else stage)) { home(stage) }
    }

    private fun home(stage: MerchantStage): BusinessHome {
        val live = stage == MerchantStage.Live
        val store = DemoCatalog.merchants.first()
        val newReviews = reviews.forStore(STORE_ID).size
        return BusinessHome(
            storeName = store.name,
            photoKey = "photo_azmar",
            stage = stage,
            closesAt = "11 PM",
            hours = LocalizedText("شەممە تا پێنجشەممە، ١١ی بەیانی تا ١١ی شەو", "Sat to Thu, 11 AM to 11 PM", "السبت إلى الخميس، ١١ ص إلى ١١ م"),
            setupDone = if (live) SetupStep.entries.toSet() else setOf(SetupStep.StoreDetails, SetupStep.OpeningHours, SetupStep.MemberOffer),
            today = if (live) BusinessToday(18, 312_000, 93_600, 6, 4.8) else BusinessToday(0, 0, 0, 0, null),
            offer = MemberOffer(LocalizedText("٣٠٪ داشکان لە هەموو شتێک", "30% off everything", "خصم ٣٠٪ على كل شيء"), store.discountPercent, "photo_azmar"),
            offerSeenThisWeek = if (live) 1_240 else 0,
            savedBy = if (live) 86 else 0,
            visits = if (live) visits else emptyList(),
            rating = 4.8,
            newReviewsThisWeek = if (live) 4 + newReviews else newReviews,
            priceReports = if (live) 1 else 0,
            services = if (live) 5 else 0,
            photos = if (live) 12 else 0,
        )
    }

    private companion object {
        // The customer side's id for Azmar Grill, so reviews written there count here.
        const val STORE_ID = "azmar"
        val visits = listOf(
            StoreVisit("v1", "Roam Ahmed", "2:14 PM", 30, 21_000, 9_000),
            StoreVisit("v2", "Lana Karim", "1:40 PM", 30, 31_500, 13_500),
            StoreVisit("v3", "Hiwa Majid", "12:55 PM", 30, 12_600, 5_400),
        )
    }
}
