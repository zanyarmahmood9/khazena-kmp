package com.khazena.khazena.core.data.city

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.city.CityChoice
import com.khazena.khazena.core.domain.city.CityRepository
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first

// shortcut: a fixed demo city list. Supabase: read active cities and their place counts.
class DataStoreCityRepository(
    private val dataStore: DataStore<Preferences>,
    private val demo: DemoDataSettings,
) : CityRepository {

    private suspend fun pickedId(): String? = dataStore.data.catch { emit(emptyPreferences()) }.first()[CITY_KEY]

    override suspend fun currentCity(): LocalizedText {
        val id = pickedId()
        return (Cities.firstOrNull { it.id == id } ?: Cities.first()).name
    }

    override suspend fun getCities(): Result<List<CityChoice>, DataError> {
        val id = pickedId()
        return demo.demoResult(emptyList()) { Cities.map { it.copy(isSelected = it.id == id) } }
    }

    override suspend fun selectCity(id: String) {
        if (Cities.any { it.id == id }) dataStore.edit { it[CITY_KEY] = id }
    }

    override suspend fun selectCurrentLocationCity() = selectCity(Cities.first().id)

    private companion object {
        val CITY_KEY = stringPreferencesKey("city_id")
    }
}

private val Cities = listOf(
    CityChoice("sulaymaniyah", LocalizedText(ckb = "سلێمانی", en = "Sulaymaniyah", ar = "السليمانية"), 420, false),
    CityChoice("erbil", LocalizedText("هەولێر", "Erbil", "أربيل"), 380, false),
    CityChoice("duhok", LocalizedText("دهۆک", "Duhok", "دهوك"), 150, false),
    CityChoice("baghdad", LocalizedText("بەغدا", "Baghdad", "بغداد"), 210, false),
    CityChoice("kirkuk", LocalizedText("کەرکووک", "Kirkuk", "كركوك"), 90, false),
    CityChoice("halabja", LocalizedText("هەڵەبجە", "Halabja", "حلبجة"), 40, false),
    CityChoice("basra", LocalizedText("بەسرە", "Basra", "البصرة"), 70, false),
)
