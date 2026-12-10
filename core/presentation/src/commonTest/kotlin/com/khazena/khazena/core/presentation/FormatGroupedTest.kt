package com.khazena.khazena.core.presentation

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatGroupedTest {

    @Test
    fun groupsPositiveNumbers() {
        assertEquals("500", formatGrouped(500))
        assertEquals("200,000", formatGrouped(200_000))
        assertEquals("1,234,567", formatGrouped(1_234_567))
    }

    @Test
    fun keepsTheMinusOutOfTheGroups() {
        assertEquals("-500", formatGrouped(-500))
        assertEquals("-200,000", formatGrouped(-200_000))
        assertEquals("-1,000", formatGrouped(-1_000))
    }
}
