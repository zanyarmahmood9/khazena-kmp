package com.khazena.khazena.feature.profile.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

enum class Gender { Male, Female }

/** What Figma 05b edits. The email comes from the sign-in provider and can't be changed here. */
data class PersonalDetails(
    val fullName: String,
    val email: String,
    val emailProvider: String?,
    val country: LocalizedText,
    val city: LocalizedText,
    val gender: Gender?,
)

data class ProfileMembership(val plan: LocalizedText, val startedOn: LocalDate, val expiresOn: LocalDate) {
    fun daysLeft(today: LocalDate): Int = today.daysUntil(expiresOn)
    fun remaining(today: LocalDate): Float {
        val total = startedOn.daysUntil(expiresOn).coerceAtLeast(1)
        return (daysLeft(today).toFloat() / total).coerceIn(0f, 1f)
    }
}

data class ProfileStats(val savedIqd: Long, val visits: Int, val savedPlaces: Int, val reviews: Int)

/** A business account linked to this member (Figma 05j·B): deleting the member also closes it. */
data class LinkedBusiness(val name: LocalizedText, val rating: Double, val reviewCount: Int, val discountPercent: Int)

data class UserProfile(
    val details: PersonalDetails,
    val phone: String,
    val membership: ProfileMembership?,
    val stats: ProfileStats,
    val inviteSeats: Int,
    val linkedBusiness: LinkedBusiness?,
) {
    val initials: String get() = details.fullName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
    val firstName: String get() = details.fullName.substringBefore(" ")
}

interface ProfileRepository {
    /** Emits after the profile changes (details saved, signed in or out), so open screens reload. */
    val changes: Flow<Unit>
    /** Cities members can live in, for the city select on Figma 05b. */
    val cities: List<LocalizedText>
    /** Null when signed out. */
    suspend fun getProfile(): Result<UserProfile?, DataError>
    suspend fun updateDetails(details: PersonalDetails): EmptyResult<DataError>
    suspend fun deleteAccount(): EmptyResult<DataError>
}
