package com.khazena.khazena.feature.search.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.khazena.khazena.feature.search.domain.MAX_RECENT_SEARCHES
import com.khazena.khazena.feature.search.domain.RecentSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// One string, newline-separated, so the order survives (a string set wouldn't keep it).
class DataStoreRecentSearchRepository(private val dataStore: DataStore<Preferences>) : RecentSearchRepository {

    override val recent: Flow<List<String>> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[RECENT_KEY].toTerms() }
        .distinctUntilChanged()

    override suspend fun add(term: String) {
        val clean = term.trim().replace('\n', ' ')
        if (clean.isEmpty()) return
        update { terms -> (listOf(clean) + terms.filterNot { it.equals(clean, ignoreCase = true) }).take(MAX_RECENT_SEARCHES) }
    }

    override suspend fun remove(term: String) = update { terms -> terms - term }

    override suspend fun clear() {
        dataStore.edit { it.remove(RECENT_KEY) }
    }

    private suspend fun update(change: (List<String>) -> List<String>) {
        dataStore.edit { it[RECENT_KEY] = change(it[RECENT_KEY].toTerms()).joinToString("\n") }
    }

    private fun String?.toTerms(): List<String> = this?.split('\n')?.filter { it.isNotBlank() }.orEmpty()

    private companion object {
        val RECENT_KEY = stringPreferencesKey("search_recent")
    }
}
