package com.khazena.khazena.feature.search.data

import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.search.domain.SearchCategory
import com.khazena.khazena.feature.search.domain.SearchFilters
import com.khazena.khazena.feature.search.domain.SearchRepository
import com.khazena.khazena.feature.search.domain.SearchResult
import com.khazena.khazena.feature.search.domain.SearchResults
import com.khazena.khazena.feature.search.domain.SearchStart
import com.khazena.khazena.feature.search.domain.TrendingSearch

// shortcut: searches a small in-memory list using the store feature's demo ids. Supabase: a full-text search RPC
// over stores and their menu items/services, with the filters as query parameters.
class FakeSearchRepository(private val demo: DemoDataSettings) : SearchRepository {

    override suspend fun getStart(): Result<SearchStart, DataError> = demo.demoResult(Start.copy(trending = emptyList())) { Start }

    override suspend fun search(query: String, filters: SearchFilters): Result<SearchResults, DataError> {
        val term = query.trim()
        return demo.demoResult(SearchResults(null, emptyList())) {
            val hits = Places.mapNotNull { place -> place.match(term) }
                .filter { !filters.openNow || it.isOpenNow }
                .filter { !filters.ratedFourPlus || it.rating >= 4.0 }
            val top = hits.firstOrNull { it.name.contains(term) }
            val rest = (hits - setOfNotNull(top)).let { others ->
                if (filters.nearestFirst) others.sortedBy { it.distanceKm } else others.sortedByDescending { it.discountPercent }
            }
            SearchResults(top, rest)
        }
    }
}

private class DemoPlace(
    val result: SearchResult,
    val items: List<LocalizedText>,
) {
    fun match(term: String): SearchResult? = when {
        term.isEmpty() -> null
        result.name.contains(term) || result.category.contains(term) -> result
        else -> items.firstOrNull { it.contains(term) }?.let { result.copy(matchedItem = it) }
    }
}

private fun LocalizedText.contains(term: String) = listOf(ckb, en, ar).any { it.contains(term, ignoreCase = true) }

private fun place(
    id: String, name: LocalizedText, category: LocalizedText, photo: String, rating: Double, reviews: Int,
    discount: Int, km: Double, open: Boolean = true, items: List<LocalizedText>,
) = DemoPlace(SearchResult(id, name, category, null, photo, rating, reviews, discount, km, open), items)

private fun t(ckb: String, en: String, ar: String) = LocalizedText(ckb, en, ar)

private val Kebab = t("کەباب", "Kebab", "كباب")

private val Places = listOf(
    place(
        "kebab_hawler", t("کەباب هەولێر", "Kebab Hawler", "كباب هولير"), t("چێشتخانە", "Restaurant", "مطعم"), "photo_kebab", 4.6, 98, 15, 1.2,
        items = listOf(Kebab, t("تکە", "Tikka", "تكة")),
    ),
    place(
        "azmar", t("ئازمەڕ گریل", "Azmar Grill", "أزمر غريل"), t("گریل", "Grill", "مشاوي"), "photo_azmar", 4.8, 126, 30, 1.4,
        items = listOf(t("پلێتی کەبابی تێکەڵ", "Mixed kebab platter", "طبق كباب مشكل"), t("شاورمە", "Shawarma", "شاورما"), t("کونافە", "Kunafa", "كنافة")),
    ),
    place(
        "shirin", t("شیرینی شیرین", "Shirin Sweets", "حلويات شيرين"), t("شیرینی", "Sweets", "حلويات"), "photo_shirin", 4.7, 203, 20, 0.9,
        items = listOf(t("کونافە", "Kunafa", "كنافة"), t("بەقلاوە", "Baklava", "بقلاوة"), t("کێک", "Cake", "كيك")),
    ),
    place(
        "naz", t("ناز کافێ", "Naz Café", "ناز كافيه"), t("کافێ", "Café", "مقهى"), "photo_naz", 4.5, 61, 10, 0.6,
        items = listOf(t("ساندویچی کەباب", "Kebab sandwiches", "سندويشات كباب"), t("قاوەی تایبەت", "Specialty coffee", "قهوة مختصة"), t("پیتزا", "Pizza", "بيتزا")),
    ),
    place(
        "bazaar", t("بازاڕی فرێش", "Bazaar Fresh Market", "بازار فريش ماركت"), t("مارکێت", "Grocery", "بقالة"), "photo_bazaar", 4.4, 77, 15, 1.1,
        items = listOf(t("بەشی گۆشتی کەباب", "Kebab meat counter", "قسم لحم الكباب"), t("میوە", "Fruit", "فواكه")),
    ),
    place(
        "lavender", t("لاڤێندەر بیوتی", "Lavender Beauty", "لافندر بيوتي"), t("ساڵۆن", "Salon", "صالون"), "photo_lavender", 4.9, 142, 25, 1.8,
        items = listOf(t("قژبڕین", "Haircut", "قص الشعر"), t("نینۆک و برژانگ", "Nails & lashes", "أظافر ورموش")),
    ),
    place(
        "goizha", t("گۆیژە کار کەیر", "Goizha Car Care", "كويژة كار كير"), t("شوشتن", "Car wash", "غسيل سيارات"), "photo_goizha", 4.6, 54, 20, 2.3, open = false,
        items = listOf(t("شوشتنی ئۆتۆمبێل", "Car wash", "غسيل سيارات"), t("گۆڕینی ڕۆن", "Oil change", "تغيير الزيت")),
    ),
    place(
        "shifa", t("دەرمانخانەی شیفا", "Shifa Pharmacy", "صيدلية شفاء"), t("دەرمانخانە", "Pharmacy", "صيدلية"), "photo_shifa", 4.7, 88, 10, 0.4,
        items = listOf(t("دەرمان", "Pharmacy", "صيدلية"), t("ڤیتامین", "Vitamins", "فيتامينات")),
    ),
)

private val Start = SearchStart(
    city = t("سلێمانی", "Sulaymaniyah", "السليمانية"),
    trending = listOf(
        TrendingSearch(t("شاورمە", "Shawarma", "شاورما"), 25, 18),
        TrendingSearch(t("قاوەی تایبەت", "Specialty coffee", "قهوة مختصة"), 20, 24),
        TrendingSearch(t("گۆڕینی ڕۆن", "Oil change", "تغيير الزيت"), 30, 9),
        TrendingSearch(t("نینۆک و برژانگ", "Nails & lashes", "أظافر ورموش"), 40, 15),
    ),
    // Same ids and art keys as Home's categories, so a tile opens the same category screen.
    categories = listOf(
        SearchCategory("food", t("خواردن و کافێ", "Food & Cafes", "مطاعم ومقاهٍ"), "cat_food"),
        SearchCategory("markets", t("مارکێت و بازاڕ", "Markets & Groceries", "أسواق وبقالة"), "cat_markets"),
        SearchCategory("automotive", t("ئۆتۆمبێل", "Automotive", "سيارات"), "cat_automotive"),
        SearchCategory("beauty", t("جوانی و تەندروستی", "Health & Beauty", "صحة وجمال"), "cat_beauty"),
        SearchCategory("fashion", t("جلوبەرگ", "Fashion", "أزياء"), "cat_fashion"),
        SearchCategory("electronics", t("ئەلیکترۆنیات", "Electronics", "إلكترونيات"), "cat_electronics"),
        SearchCategory("services", t("خزمەتگوزاری", "Services", "خدمات"), "cat_services"),
        SearchCategory("entertainment", t("کات بەسەربردن", "Entertainment", "ترفيه"), "cat_entertainment"),
    ),
    suggestions = listOf(Kebab, t("پیتزا", "Pizza", "بيتزا"), t("شوشتنی ئۆتۆمبێل", "Car wash", "غسيل سيارات"), t("قژبڕین", "Haircut", "قص الشعر")),
)
