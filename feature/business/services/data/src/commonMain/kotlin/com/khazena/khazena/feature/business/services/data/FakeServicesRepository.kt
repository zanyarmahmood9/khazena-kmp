package com.khazena.khazena.feature.business.services.data

import com.khazena.khazena.core.data.demo.DemoCatalog
import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import com.khazena.khazena.feature.business.services.domain.ServicesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// shortcut: the menu lives in memory for the demo; swap for Supabase tables (categories, services) with the backend.
class FakeServicesRepository(private val demo: DemoDataSettings) : ServicesRepository {

    private val store = DemoCatalog.merchants.first()
    private val state = MutableStateFlow(seed())
    override val menu: Flow<ServiceMenu> = state

    override suspend fun getMenu(): Result<ServiceMenu, DataError> {
        val result = demo.demoResult(empty = state.value.copy(categories = emptyList(), services = emptyList())) {
            // Back from the demo's empty mode, the sample menu returns.
            state.value.takeIf { it.services.isNotEmpty() } ?: seed()
        }
        if (result is Result.Success) state.value = result.data
        return result
    }

    override suspend fun saveService(service: Service): EmptyResult<DataError> = edit { menu ->
        val exists = menu.services.any { it.id == service.id }
        menu.copy(services = if (exists) menu.services.map { if (it.id == service.id) service else it } else menu.services + service)
    }

    override suspend fun deleteService(id: String): EmptyResult<DataError> = edit { menu ->
        menu.copy(services = menu.services.filterNot { it.id == id })
    }

    override suspend fun setVisible(id: String, visible: Boolean): EmptyResult<DataError> = edit { menu ->
        menu.copy(services = menu.services.map { if (it.id == id) it.copy(isVisible = visible) else it })
    }

    override suspend fun saveCategory(category: ServiceCategory): EmptyResult<DataError> = edit { menu ->
        val exists = menu.categories.any { it.id == category.id }
        menu.copy(categories = if (exists) menu.categories.map { if (it.id == category.id) category else it } else menu.categories + category)
    }

    override suspend fun deleteCategory(id: String): EmptyResult<DataError> = edit { menu ->
        val remaining = menu.categories.filterNot { it.id == id }
        val moved = menu.services.any { it.categoryId == id }
        menu.copy(
            categories = if (moved && remaining.none { it.id == OTHER_ID }) remaining + other else remaining,
            services = menu.services.map { if (it.categoryId == id) it.copy(categoryId = OTHER_ID) else it },
        )
    }

    override suspend fun moveCategory(from: Int, to: Int): EmptyResult<DataError> = edit { menu ->
        val list = menu.categories.toMutableList()
        if (from !in list.indices || to !in list.indices) return@edit menu
        list.add(to, list.removeAt(from))
        menu.copy(categories = list)
    }

    private fun edit(change: (ServiceMenu) -> ServiceMenu): EmptyResult<DataError> {
        state.update(change)
        return Result.Success(Unit)
    }

    private fun seed() = ServiceMenu(
        storeName = store.name,
        offerPercent = store.discountPercent,
        categories = listOf(
            ServiceCategory("grills", LocalizedText("گرێڵ", "Grills", "مشاوي"), CategoryColour.Sun),
            ServiceCategory("soups", LocalizedText("شۆربا", "Soups", "شوربات"), CategoryColour.Ember),
            ServiceCategory("desserts", LocalizedText("شیرینی", "Desserts", "حلويات"), CategoryColour.Violet),
            ServiceCategory("drinks", LocalizedText("خواردنەوە", "Drinks", "مشروبات"), CategoryColour.Ink),
        ),
        services = listOf(
            Service(
                "kebab-platter",
                LocalizedText("پلێتی کەبابی مریشک", "Chicken Kebab Platter", "طبق كباب دجاج"),
                LocalizedText("دوو شیشی مریشک، برنج، سەوزەی برژاو و نانی تازە", "Two chicken skewers, rice, grilled veg and fresh bread", "سيخان دجاج، أرز، خضار مشوية وخبز طازج"),
                "grills", 12_000, isPopular = true, photoKeys = listOf("dish_kebab_platter", "dish_mixed_grill"),
                orderedThisMonth = 46, rating = 4.8, reviewCount = 12,
            ),
            Service(
                "mixed-grill",
                LocalizedText("گرێڵی تێکەڵ بۆ دوو کەس", "Mixed Grill for Two", "مشاوي مشكلة لشخصين"),
                LocalizedText("کەبابی بەرخ، تکەی مریشک و کفتە لەگەڵ تەنیشتەکان بۆ دوو کەس", "Lamb kebab, chicken tikka and kofta with sides for two", "كباب لحم، تكة دجاج وكفتة مع المقبلات لشخصين"),
                "grills", 30_000, isPopular = true, photoKeys = listOf("dish_mixed_grill"),
                orderedThisMonth = 31, rating = 4.7, reviewCount = 9,
            ),
            Service(
                "chicken-shish",
                LocalizedText("شیشی مریشک", "Chicken Shish", "شيش دجاج"),
                LocalizedText("لەگەڵ زەڵاتە و سۆسی سیر", "Served with salad and garlic sauce", "مع السلطة وصلصة الثوم"),
                "grills", 9_000,
                orderedThisMonth = 18, rating = 4.5, reviewCount = 4,
            ),
            Service(
                "lentil-soup",
                LocalizedText("شۆربای نیسکی سوور", "Red Lentil Soup", "شوربة عدس أحمر"),
                LocalizedText("نیسکی هێواش لێنراو لەگەڵ لیمۆ و نانی برژاو", "Slow-cooked lentils with lemon and toasted bread", "عدس مطبوخ ببطء مع الليمون والخبز المحمص"),
                "soups", 4_000, photoKeys = listOf("dish_lentil_soup"),
                orderedThisMonth = 22, rating = 4.6, reviewCount = 5,
            ),
            Service(
                "tomato-soup",
                LocalizedText("شۆربای تەماتە", "Tomato Soup", "شوربة طماطم"),
                LocalizedText("تەماتەی برژاو و ڕەیحان", "Roasted tomato and basil", "طماطم مشوية وريحان"),
                "soups", 3_500,
            ),
            Service(
                "kunafa",
                LocalizedText("کونافە بە فستق", "Kunafa with Pistachio", "كنافة بالفستق"),
                LocalizedText("کونافەی گەرم، پەنیری شیرین و فستقی هاڕاو", "Warm kunafa, sweet cheese and crushed pistachio", "كنافة دافئة، جبنة حلوة وفستق مطحون"),
                "desserts", 8_000, isVisible = false, photoKeys = listOf("dish_kunafa"),
            ),
            Service(
                "baklava",
                LocalizedText("بەقلاوە", "Baklava", "بقلاوة"),
                LocalizedText("شەش پارچە بە گوێز و هەنگوین", "Six pieces with walnut and honey", "ست قطع بالجوز والعسل"),
                "desserts", 6_000,
                orderedThisMonth = 12,
            ),
            Service(
                "fresh-juice",
                LocalizedText("شەربەتی تازە", "Fresh Juice", "عصير طازج"),
                LocalizedText("پرتەقاڵ یان هەنار", "Orange or pomegranate", "برتقال أو رمان"),
                "drinks", 3_000,
                orderedThisMonth = 40,
            ),
            Service(
                "mint-lemonade",
                LocalizedText("لیمۆناتەی پونگ", "Mint Lemonade", "ليموناضة بالنعناع"),
                LocalizedText("لیمۆی تازە و پونگ", "Fresh lemon and mint", "ليمون طازج ونعناع"),
                "drinks", 3_500,
            ),
            Service(
                "ayran",
                LocalizedText("دۆی تازە", "Fresh Ayran", "لبن عيران طازج"),
                LocalizedText("دۆی سارد بە پونگی وشک", "Chilled yoghurt drink with dried mint", "لبن بارد بالنعناع المجفف"),
                "drinks", 1_500,
                orderedThisMonth = 24,
            ),
            Service(
                "tea",
                LocalizedText("چا", "Kurdish Tea", "شاي كردي"),
                LocalizedText("چای ڕەش لە ئیستیکان", "Black tea in a glass", "شاي أسود في استكان"),
                "drinks", 1_000,
                orderedThisMonth = 64,
            ),
        ),
    )

    private companion object {
        const val OTHER_ID = "other"
        val other = ServiceCategory(OTHER_ID, LocalizedText("هیتر", "Other", "أخرى"), CategoryColour.Ink)
    }
}
