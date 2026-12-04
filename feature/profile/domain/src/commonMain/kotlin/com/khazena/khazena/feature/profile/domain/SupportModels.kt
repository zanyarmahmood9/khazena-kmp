package com.khazena.khazena.feature.profile.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result

data class FaqEntry(val id: String, val question: LocalizedText, val answer: LocalizedText)

/** The "Talk to us" channels on Figma 05e. [whatsapp] and [phone] are full international numbers. */
data class SupportContacts(val whatsapp: String, val phone: String, val phoneHours: String, val email: String)

data class HelpCenter(val contacts: SupportContacts, val faqs: List<FaqEntry>)

interface SupportRepository {
    suspend fun getHelpCenter(): Result<HelpCenter, DataError>
}
