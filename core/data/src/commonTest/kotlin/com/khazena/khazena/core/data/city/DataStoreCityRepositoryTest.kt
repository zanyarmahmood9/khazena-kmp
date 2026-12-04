package com.khazena.khazena.core.data.city

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.khazena.khazena.core.data.demo.InMemoryDemoDataSettings
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DataStoreCityRepositoryTest {

    private class InMemoryDataStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private val store = InMemoryDataStore()

    @Test
    fun nothingIsPickedUntilTheUserPicks() = runTest {
        val repository = DataStoreCityRepository(store, InMemoryDemoDataSettings())
        val cities = (repository.getCities() as Result.Success).data
        assertTrue(cities.none { it.isSelected })
        assertEquals("Sulaymaniyah", repository.currentCity().en)
    }

    @Test
    fun pickedCitySurvivesANewRepository() = runTest {
        DataStoreCityRepository(store, InMemoryDemoDataSettings()).selectCity("erbil")

        val reopened = DataStoreCityRepository(store, InMemoryDemoDataSettings())
        assertEquals("Erbil", reopened.currentCity().en)
        assertEquals("erbil", (reopened.getCities() as Result.Success).data.single { it.isSelected }.id)
    }

    @Test
    fun unknownCityIsIgnored() = runTest {
        val repository = DataStoreCityRepository(store, InMemoryDemoDataSettings())
        repository.selectCity("atlantis")
        assertEquals("Sulaymaniyah", repository.currentCity().en)
    }
}
