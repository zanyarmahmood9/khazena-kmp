package com.khazena.khazena.feature.business.scan.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class NormalizeMemberCodeTest {

    @Test
    fun keepsAsciiLettersAndDigitsUpperCased() = assertEquals("48210937AB", normalizeMemberCode("4821 0937-ab"))

    @Test
    fun mapsArabicIndicDigits() = assertEquals("48210937AB", normalizeMemberCode("٤٨٢١ ٠٩٣٧ AB"))

    @Test
    fun mapsExtendedArabicIndicDigits() = assertEquals("48210937AB", normalizeMemberCode("۴۸۲۱۰۹۳۷ab"))

    @Test
    fun dropsNonAsciiLetters() = assertEquals("12", normalizeMemberCode("ئ1ب2"))
}
