package com.khazena.khazena.feature.search.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DataStoreRecentSearchRepositoryTest {

    private class InMemoryDataStore : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        override val data: Flow<Preferences> = state
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private val repository = DataStoreRecentSearchRepository(InMemoryDataStore())

    @Test
    fun newestFirstWithoutDuplicates() = runTest {
        repository.add("kebab")
        repository.add("pizza")
        repository.add("Kebab ")
        assertEquals(listOf("Kebab", "pizza"), repository.recent.first())
    }

    @Test
    fun keepsOnlyTheLatestEight() = runTest {
        (1..10).forEach { repository.add("term $it") }
        assertEquals((10 downTo 3).map { "term $it" }, repository.recent.first())
    }

    @Test
    fun blankTermsAreIgnoredAndRemoveAndClearWork() = runTest {
        repository.add("   ")
        repository.add("car wash")
        repository.add("haircut")
        repository.remove("car wash")
        assertEquals(listOf("haircut"), repository.recent.first())
        repository.clear()
        assertEquals(emptyList(), repository.recent.first())
    }
}
