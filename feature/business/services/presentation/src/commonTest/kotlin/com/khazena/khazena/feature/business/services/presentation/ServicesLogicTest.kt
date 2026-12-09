package com.khazena.khazena.feature.business.services.presentation

import androidx.compose.ui.text.AnnotatedString
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import kotlin.test.Test
import kotlin.test.assertEquals

class ServicesLogicTest {

    private fun text(en: String) = LocalizedText("ku-$en", en, "ar-$en")
    private val menu = ServiceMenu(
        storeName = text("Azmar"),
        offerPercent = 30,
        categories = listOf(
            ServiceCategory("grills", text("Grills"), CategoryColour.Sun),
            ServiceCategory("drinks", text("Drinks"), CategoryColour.Ink),
            ServiceCategory("empty", text("Empty"), CategoryColour.Violet),
        ),
        services = listOf(
            Service("kebab", text("Kebab"), text("Skewers"), "grills", 12_000, isPopular = true),
            Service("shish", text("Shish"), text("Salad"), "grills", 9_000),
            Service("tea", text("Tea"), text("Glass"), "drinks", 1_000),
        ),
    )

    @Test
    fun allKeepsCategoryOrderAndDropsEmptyCategories() {
        assertEquals(listOf("grills", "drinks"), menu.sections("", MenuFilter.All).map { it.first.id })
    }

    @Test
    fun popularAndCategoryFiltersNarrowTheList() {
        assertEquals(listOf("kebab"), menu.sections("", MenuFilter.Popular).flatMap { it.second }.map { it.id })
        assertEquals(listOf("tea"), menu.sections("", MenuFilter.Category("drinks")).flatMap { it.second }.map { it.id })
    }

    @Test
    fun searchMatchesAnyLanguageAndDescription() {
        assertEquals(listOf("shish"), menu.sections("salad", MenuFilter.All).flatMap { it.second }.map { it.id })
        assertEquals(listOf("tea"), menu.sections("ku-te", MenuFilter.All).flatMap { it.second }.map { it.id })
    }

    @Test
    fun memberPriceTakesTheOffer() {
        assertEquals(8_400, menu.memberPrice(12_000))
    }

    @Test
    fun priceGroupsThousandsAndKeepsTheCursorInStep() {
        val out = ThousandsTransformation.filter(AnnotatedString("1234567"))
        assertEquals("1,234,567", out.text.text)
        // Cursor after "1" sits after "1,"; at the end it sits at the end.
        assertEquals(2, out.offsetMapping.originalToTransformed(1))
        assertEquals(9, out.offsetMapping.originalToTransformed(7))
        (0..7).forEach { assertEquals(it, out.offsetMapping.transformedToOriginal(out.offsetMapping.originalToTransformed(it))) }
        assertEquals("12,000", ThousandsTransformation.filter(AnnotatedString("12000")).text.text)
        assertEquals("", ThousandsTransformation.filter(AnnotatedString("")).text.text)
    }
}
