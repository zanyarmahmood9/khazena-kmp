package com.khazena.khazena.feature.profile.data

import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.profile.domain.PlaceCategory
import com.khazena.khazena.feature.profile.domain.SavedPlace
import com.khazena.khazena.feature.profile.domain.SavedPlacesRepository

// shortcut: details for the demo stores only, using the store feature's ids. Supabase: join saved_places to stores.
class FakeSavedPlacesRepository(private val demo: DemoDataSettings) : SavedPlacesRepository {
    override suspend fun getPlaces(ids: Set<String>): Result<List<SavedPlace>, DataError> =
        demo.demoResult(emptyList()) { Places.filter { it.id in ids } }
}

private fun t(ckb: String, en: String, ar: String) = LocalizedText(ckb, en, ar)

private val Food = PlaceCategory("food", t("خواردن و کافێ", "Food & Cafes", "مطاعم ومقاهٍ"))
private val Beauty = PlaceCategory("beauty", t("تەندروستی و جوانی", "Health & Beauty", "صحة وجمال"))
private val Cars = PlaceCategory("cars", t("ئۆتۆمبێل", "Automotive", "سيارات"))
private val Fitness = PlaceCategory("fitness", t("وەرزش", "Fitness", "لياقة"))
private val SalimSt = t("شەقامی سالم", "Salim St", "شارع سالم")

private val Places = listOf(
    SavedPlace("lavender", t("لاڤێندەر بیوتی", "Lavender Beauty", "لافندر بيوتي"), t("ساڵۆن", "Salon", "صالون"), Beauty, "photo_lavender", 2.3, 4.9, 40, true, null, SalimSt, 35.5612, 45.4371, 0.82f, 0.22f),
    SavedPlace("azmar", t("ئازمەڕ گریل", "Azmar Grill", "أزمر غريل"), t("گریل", "Grill", "مشاوي"), Food, "photo_azmar", 1.4, 4.8, 30, true, null, SalimSt, 35.5605, 45.4302, 0.25f, 0.38f),
    SavedPlace("goizha", t("گۆیژە کار کەیر", "Goizha Car Care", "كويژة كار كير"), t("شوشتنی ئۆتۆمبێل", "Car wash", "غسيل سيارات"), Cars, "photo_goizha", 3.1, 4.6, 25, false, t("٩ی بەیانی دەکرێتەوە", "Opens 9 AM", "يفتح 9 ص"), t("ڕاپەڕین", "Raparin", "رابرين"), 35.5701, 45.4452, 0.88f, 0.6f),
    SavedPlace("iron", t("ئایرن جیم", "Iron Gym", "آيرن جيم"), t("جیم", "Gym", "نادي رياضي"), Fitness, "photo_iron", 1.8, 4.7, 20, true, null, t("بەختیاری", "Bakhtiari", "بختياري"), 35.5552, 45.4255, 0.18f, 0.78f),
    SavedPlace("shirin", t("شیرین هاولەر", "Sweet Hawler", "حلويات هولير"), t("شیرینی", "Sweets", "حلويات"), Food, "photo_shirin", 0.9, 4.5, 15, true, null, t("سەرچنار", "Sarchinar", "سرچنار"), 35.5577, 45.4398, 0.58f, 0.84f),
    SavedPlace("naz", t("ناز کافێ", "Naz Café", "ناز كافيه"), t("کافێ", "Café", "مقهى"), Food, "photo_naz", 0.6, 4.6, 10, true, null, SalimSt, 35.5631, 45.4329, 0.42f, 0.14f),
)
