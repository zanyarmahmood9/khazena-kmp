package com.khazena.khazena.feature.onboarding.presentation

import androidx.lifecycle.SavedStateHandle
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.language.AppLanguage
import com.khazena.khazena.core.domain.language.LanguageRepository
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.onboarding.presentation.intro.IntroAction
import com.khazena.khazena.feature.onboarding.presentation.intro.IntroEvent
import com.khazena.khazena.feature.onboarding.presentation.intro.IntroViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelsTest {

    private class FakeLanguageRepository : LanguageRepository {
        override val language = MutableStateFlow(AppLanguage.CKB)
        override suspend fun setLanguage(language: AppLanguage) {
            this.language.value = language
        }
    }

    private class FakeCityRepository : CityRepository {
        var picked: String? = null
        override suspend fun currentCity() = LocalizedText("", picked ?: "sulaymaniyah", "")
        override suspend fun getCities(): Result<List<CityChoice>, DataError> =
            Result.Success(listOf("sulaymaniyah", "erbil").map { CityChoice(it, LocalizedText("", it, ""), 1, it == picked) })
        override suspend fun selectCity(id: String) {
            picked = id
        }
        override suspend fun selectCurrentLocationCity() = selectCity("sulaymaniyah")
    }

    private val languages = FakeLanguageRepository()
    private val cities = FakeCityRepository()
    private val events = mutableListOf<IntroEvent>()

    private fun TestScope.viewModel(handle: SavedStateHandle = SavedStateHandle()) =
        IntroViewModel(handle, languages, cities).also { vm ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.collect { events += it } }
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun introNextAdvancesPagesThenAsksForCity() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(IntroAction.OnNextClick)
        viewModel.onAction(IntroAction.OnNextClick)
        assertEquals(2, viewModel.state.value.page)

        viewModel.onAction(IntroAction.OnNextClick)
        assertIs<LoadState.Data<*>>(viewModel.state.value.cities)
        assertEquals(emptyList(), events)
    }

    @Test
    fun pickingCitySavesItAndFinishes() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(IntroAction.OnSkipClick)

        viewModel.onAction(IntroAction.OnCityPick("erbil"))
        assertEquals("erbil", cities.picked)
        assertNull(viewModel.state.value.cities)
        assertEquals(listOf<IntroEvent>(IntroEvent.Finished), events)
    }

    @Test
    fun grantedLocationPreselectsCityForConfirmation() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(IntroAction.OnLocationAnswered(granted = true))
        val shown = (viewModel.state.value.cities as LoadState.Data).value
        assertTrue(shown.single { it.isSelected }.id == "sulaymaniyah")
        assertEquals(emptyList(), events)
    }

    @Test
    fun deniedLocationShowsCitiesWithNothingPicked() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(IntroAction.OnLocationAnswered(granted = false))
        val shown = (viewModel.state.value.cities as LoadState.Data).value
        assertTrue(shown.none { it.isSelected })
    }

    @Test
    fun dismissingCitySheetStillFinishes() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(IntroAction.OnSkipClick)

        viewModel.onAction(IntroAction.OnCitySheetDismiss)
        assertEquals(listOf<IntroEvent>(IntroEvent.Finished), events)
        assertNull(cities.picked)
    }

    @Test
    fun deniedUseLocationKeepsCitySheetOpen() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(IntroAction.OnUseLocationAnswered(granted = false))
        assertIs<LoadState.Data<*>>(viewModel.state.value.cities)
        assertEquals(emptyList(), events)
    }

    @Test
    fun appliedLanguageIsSaved() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(IntroAction.OnLanguageClick)
        assertTrue(viewModel.state.value.isLanguageSheetOpen)
        viewModel.onAction(IntroAction.OnPickLanguage(AppLanguage.EN))
        viewModel.onAction(IntroAction.OnApplyLanguage)

        assertEquals(AppLanguage.EN, languages.language.value)
        assertEquals(false, viewModel.state.value.isLanguageSheetOpen)
    }

    @Test
    fun dismissedLanguageSheetChangesNothing() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(IntroAction.OnLanguageClick)
        viewModel.onAction(IntroAction.OnPickLanguage(AppLanguage.AR))
        viewModel.onAction(IntroAction.OnDismissLanguageSheet)

        assertEquals(AppLanguage.CKB, languages.language.value)
        assertEquals(AppLanguage.CKB, viewModel.state.value.pickedLanguage)
    }

    @Test
    fun introBackGoesToPreviousPageAndStopsAtFirst() = runTest {
        val viewModel = viewModel(SavedStateHandle(mapOf("page" to 2)))

        viewModel.onAction(IntroAction.OnBackClick)
        assertEquals(1, viewModel.state.value.page)
        viewModel.onAction(IntroAction.OnBackClick)
        viewModel.onAction(IntroAction.OnBackClick)
        assertEquals(0, viewModel.state.value.page)
    }

    @Test
    fun introRestoresPageFromSavedState() = runTest {
        val viewModel = IntroViewModel(SavedStateHandle(mapOf("page" to 1)), languages, cities)
        assertEquals(1, viewModel.state.value.page)
    }
}
