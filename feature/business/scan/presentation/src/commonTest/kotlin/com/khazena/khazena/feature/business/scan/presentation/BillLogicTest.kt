package com.khazena.khazena.feature.business.scan.presentation

import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.feature.business.scan.domain.ScannedMember
import com.khazena.khazena.feature.business.scan.domain.normalizeMemberCode
import com.khazena.khazena.feature.business.services.domain.CategoryColour
import com.khazena.khazena.feature.business.services.domain.Service
import com.khazena.khazena.feature.business.services.domain.ServiceCategory
import com.khazena.khazena.feature.business.services.domain.ServiceMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Clock

class BillLogicTest {

    private fun text(en: String) = LocalizedText(en, en, en)
    private val member = ScannedMember("m1", "Bandy Kamal", "BK", text("1-Year Premium"), 30, Clock.System.now())
    private fun service(id: String, price: Long, category: String = "grills", visible: Boolean = true, popular: Boolean = false) =
        Service(id, text(id), text(""), category, price, isVisible = visible, isPopular = popular)
    private val menu = ServiceMenu(
        text("Azmar"),
        30,
        listOf(ServiceCategory("grills", text("Grills"), CategoryColour.Sun), ServiceCategory("drinks", text("Drinks"), CategoryColour.Ink)),
        listOf(service("kebab", 12_000, popular = true), service("ayran", 1_500, "drinks"), service("hidden", 9_000, visible = false)),
    )

    @Test
    fun pickedItemsMatchFigmaTotals() {
        val bill = BillState(member, menu, picks = mapOf("kebab" to 1, "ayran" to 2))
        assertEquals(15_000, bill.subtotal)
        assertEquals(4_500, bill.discount)
        assertEquals(10_500, bill.total)
        assertEquals(3, bill.pickedCount)
    }

    @Test
    fun keypadBillWhenNoVisibleServices() {
        val bill = BillState(member, menu.copy(services = listOf(service("hidden", 9_000, visible = false))), typed = "30000")
        assertFalse(bill.usesMenu)
        assertEquals(9_000, bill.discount)
        assertEquals(21_000, bill.total)
    }

    @Test
    fun filtersSkipEmptyCategoriesAndHiddenServices() {
        val bill = BillState(member, menu)
        assertEquals(listOf(BillFilter.All, BillFilter.Popular, BillFilter.Category("grills"), BillFilter.Category("drinks")), bill.filters)
        assertEquals(listOf("kebab"), bill.shown(BillFilter.Popular).map { it.id })
        assertEquals(listOf("ayran"), bill.copy(query = "AYR").shown(BillFilter.All).map { it.id })
    }

    @Test
    fun scannedAndTypedCodesNormaliseAlike() {
        assertEquals("482109377Q", normalizeMemberCode("4821 · 0937 · 7Q"))
        assertEquals("482109377Q", normalizeMemberCode("4821-0937-7q"))
    }
}
