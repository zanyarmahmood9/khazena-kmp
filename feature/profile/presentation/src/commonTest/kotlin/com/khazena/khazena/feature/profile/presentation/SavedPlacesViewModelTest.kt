package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.domain.saved.SavedPlaces
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.profile.domain.PlaceCategory
import com.khazena.khazena.feature.profile.domain.SavedPlace
import com.khazena.khazena.feature.profile.domain.SavedPlacesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class SavedPlacesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val text = LocalizedText("", "x", "")
    private val food = PlaceCategory("food", text)
    private val gym = PlaceCategory("gym", text)

    private fun place(id: String, category: PlaceCategory, discount: Int, km: Double) =
        SavedPlace(id, text, text, category, "photo_$id", km, 4.5, discount, true, null, text, 0.0, 0.0, 0.5f, 0.5f)

    private val all = listOf(place("a", food, 10, 0.5), place("b", food, 40, 2.0), place("c", gym, 20, 1.0))

    private val saved = object : SavedPlaces {
        override val ids = MutableStateFlow(setOf("a", "b", "c"))
        override fun setSaved(storeId: String, saved: Boolean) = ids.update { if (saved) it + storeId else it - storeId }
    }

    private val notifications = object : NotificationPreferences {
        override val enabled = MutableStateFlow(true)
        override suspend fun setEnabled(enabled: Boolean) {
            this.enabled.value = enabled
        }
    }

    private val repository = object : SavedPlacesRepository {
        override suspend fun getPlaces(ids: Set<String>): Result<List<SavedPlace>, DataError> = Result.Success(all.filter { it.id in ids })
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun sortsByDiscountThenDistanceAndFiltersByCategory() = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        val viewModel = SavedPlacesViewModel(repository, saved, notifications)
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()
        assertEquals(listOf("b", "c", "a"), viewModel.state.value.shown.map { it.id })

        viewModel.onAction(SavedPlacesAction.OnSortClick)
        advanceUntilIdle()
        assertEquals(listOf("a", "c", "b"), viewModel.state.value.shown.map { it.id })

        viewModel.onAction(SavedPlacesAction.OnCategoryClick("gym"))
        advanceUntilIdle()
        assertEquals(listOf("c"), viewModel.state.value.shown.map { it.id })
    }

    @Test
    fun unsaveHidesThePlaceUntilUndoAndTheToastExpires() = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        val viewModel = SavedPlacesViewModel(repository, saved, notifications)
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        viewModel.onAction(SavedPlacesAction.OnUnsaveClick("b"))
        advanceTimeBy(1.seconds)
        assertEquals("b", viewModel.state.value.removed?.id)
        assertEquals(listOf("c", "a"), viewModel.state.value.shown.map { it.id })

        viewModel.onAction(SavedPlacesAction.OnUndoClick)
        advanceUntilIdle()
        assertNull(viewModel.state.value.removed)
        assertEquals(setOf("a", "b", "c"), saved.ids.value)

        listOf("a", "b", "c").forEach { viewModel.onAction(SavedPlacesAction.OnUnsaveClick(it)); advanceTimeBy(1.seconds) }
        advanceUntilIdle()
        assertIs<LoadState.Empty>(viewModel.state.value.places)
        assertNull(viewModel.state.value.removed)
    }
}
