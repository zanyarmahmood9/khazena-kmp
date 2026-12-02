package com.khazena.khazena.feature.business.home.presentation

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.merchant.MerchantRepository
import com.khazena.khazena.core.domain.merchant.MerchantStage
import com.khazena.khazena.core.domain.notifications.UnreadNotifications
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.business.home.domain.BusinessHome
import com.khazena.khazena.feature.business.home.domain.BusinessHomeRepository
import com.khazena.khazena.feature.business.home.domain.BusinessToday
import com.khazena.khazena.feature.business.home.domain.MemberOffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class BusinessHomeViewModelTest {

    private class FakeMerchant : MerchantRepository {
        override val stage = MutableStateFlow(MerchantStage.Live)
        override fun showNextDemoStage() {
            stage.value = MerchantStage.entries[(stage.value.ordinal + 1) % MerchantStage.entries.size]
        }
    }

    private val merchant = FakeMerchant()

    private val repository = object : BusinessHomeRepository {
        override suspend fun getHome(): Result<BusinessHome, DataError> = Result.Success(
            BusinessHome(
                storeName = LocalizedText("", "Azmar Grill", ""),
                photoKey = "",
                stage = merchant.stage.value,
                hours = LocalizedText("", "", ""),
                setupDone = emptySet(),
                today = BusinessToday(0, 0, 0, 0, null),
                offer = MemberOffer(LocalizedText("", "", ""), 30, ""),
                offerSeenThisWeek = 0,
                savedBy = 0,
                visits = emptyList(),
                rating = 4.8,
                newReviewsThisWeek = 0,
                priceReports = 0,
                services = 0,
                photos = 0,
            ),
        )
    }

    private val cities = object : CityRepository {
        var current = LocalizedText("", "Sulaymaniyah", "")
        override suspend fun currentCity() = current
        override suspend fun getCities(): Result<List<CityChoice>, DataError> =
            Result.Success(listOf(CityChoice("erbil", LocalizedText("", "Erbil", ""), 10, false)))
        override suspend fun selectCity(id: String) { current = LocalizedText("", "Erbil", "") }
        override suspend fun selectCurrentLocationCity() = Unit
    }

    private val unread = object : UnreadNotifications {
        override val unreadCount = flowOf(3)
    }

    // Thursday 2 Dec 2027, 9 AM.
    private fun TestScope.viewModel() = BusinessHomeViewModel(repository, merchant, cities, unread, now = { LocalDateTime(2027, 12, 2, 9, 0) }).also { vm ->
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
    }

    private fun BusinessHomeViewModel.stage() = (state.value.content.content as LoadState.Data).value.stage

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsHomeWithDayAndUnread() = runTest {
        val viewModel = viewModel()
        assertEquals(MerchantStage.Live, viewModel.stage())
        assertEquals(Daypart.Morning, viewModel.state.value.daypart)
        assertEquals(3, viewModel.state.value.weekday)
        assertEquals(3, viewModel.state.value.unreadNotifications)
    }

    @Test
    fun demoStageClickReloadsWithNextStage() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(BusinessHomeAction.OnDemoStageClick)
        assertEquals(MerchantStage.InReview, viewModel.stage())
        viewModel.onAction(BusinessHomeAction.OnDemoStageClick)
        assertEquals(MerchantStage.FirstDay, viewModel.stage())
    }

    @Test
    fun cityShowsAndPickingClosesSheetAndUpdatesIt() = runTest {
        val viewModel = viewModel()
        assertEquals("Sulaymaniyah", viewModel.state.value.city?.en)
        viewModel.onAction(BusinessHomeAction.OnCityClick)
        assertEquals(1, (viewModel.state.value.cities as LoadState.Data).value.size)
        viewModel.onAction(BusinessHomeAction.OnCityPick("erbil"))
        assertEquals(null, viewModel.state.value.cities)
        assertEquals("Erbil", viewModel.state.value.city?.en)
    }

    @Test
    fun compactNumbers() {
        assertEquals("0", compact(0))
        assertEquals("950", compact(950))
        assertEquals("93.6k", compact(93_600))
        assertEquals("12k", compact(12_000))
        assertEquals("4.8", formatRating(4.8))
        assertEquals("5.0", formatRating(5.0))
    }
}
