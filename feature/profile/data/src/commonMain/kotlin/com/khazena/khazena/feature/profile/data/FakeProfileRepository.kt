package com.khazena.khazena.feature.profile.data

import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.core.domain.session.SessionRepository
import com.khazena.khazena.feature.profile.domain.Gender
import com.khazena.khazena.feature.profile.domain.LinkedBusiness
import com.khazena.khazena.feature.profile.domain.PersonalDetails
import com.khazena.khazena.feature.profile.domain.ProfileMembership
import com.khazena.khazena.feature.profile.domain.ProfileRepository
import com.khazena.khazena.feature.profile.domain.ProfileStats
import com.khazena.khazena.feature.profile.domain.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.milliseconds

// shortcut: demo member kept in memory; edits last until the app restarts.
// Supabase: a profiles row per auth user, updated in place; delete via an edge function that removes the auth user.
class FakeProfileRepository(
    private val demo: DemoDataSettings,
    private val session: SessionRepository,
) : ProfileRepository {

    private val details = MutableStateFlow(DemoDetails)

    override val cities: List<LocalizedText> = Cities

    override val changes: Flow<Unit> = merge(details.drop(1).map { }, session.isSignedIn.drop(1).map { })

    override suspend fun getProfile(): Result<UserProfile?, DataError> {
        val signedIn = session.isSignedIn.first()
        return demo.demoResult(empty = null) { if (signedIn) DemoProfile.copy(details = details.value) else null }
    }

    override suspend fun updateDetails(details: PersonalDetails): EmptyResult<DataError> {
        delay(SAVE_LATENCY)
        this.details.value = details
        return Result.Success(Unit)
    }

    override suspend fun deleteAccount(): EmptyResult<DataError> {
        delay(SAVE_LATENCY)
        details.value = DemoDetails
        session.signOut()
        return Result.Success(Unit)
    }
}

private val SAVE_LATENCY = 700.milliseconds

private val Cities = listOf(
    LocalizedText(ckb = "سلێمانی", en = "Sulaymaniyah", ar = "السليمانية"),
    LocalizedText(ckb = "هەولێر", en = "Erbil", ar = "أربيل"),
    LocalizedText(ckb = "دهۆک", en = "Duhok", ar = "دهوك"),
    LocalizedText(ckb = "هەڵەبجە", en = "Halabja", ar = "حلبجة"),
    LocalizedText(ckb = "کەرکووک", en = "Kirkuk", ar = "كركوك"),
    LocalizedText(ckb = "بەغدا", en = "Baghdad", ar = "بغداد"),
    LocalizedText(ckb = "بەسرە", en = "Basra", ar = "البصرة"),
)

private val DemoDetails = PersonalDetails(
    fullName = "Bandy Kamal",
    email = "bandy.kamal@gmail.com",
    emailProvider = "Google",
    country = LocalizedText(ckb = "عێراق", en = "Iraq", ar = "العراق"),
    city = LocalizedText(ckb = "سلێمانی", en = "Sulaymaniyah", ar = "السليمانية"),
    gender = Gender.Male,
)

private val DemoProfile = UserProfile(
    details = DemoDetails,
    phone = "+964 750 482 1093",
    membership = ProfileMembership(
        plan = LocalizedText(ckb = "پریمیۆمی ساڵانە", en = "1-Year Premium", ar = "بريميوم سنوي"),
        startedOn = LocalDate(2026, 10, 12),
        expiresOn = LocalDate(2027, 10, 12),
    ),
    stats = ProfileStats(savedIqd = 186_500, visits = 23, savedPlaces = 6, reviews = 4),
    inviteSeats = 2,
    linkedBusiness = LinkedBusiness(LocalizedText(ckb = "ئازمەڕ گریل", en = "Azmar Grill", ar = "أزمر غريل"), 4.8, 126, 30),
)
