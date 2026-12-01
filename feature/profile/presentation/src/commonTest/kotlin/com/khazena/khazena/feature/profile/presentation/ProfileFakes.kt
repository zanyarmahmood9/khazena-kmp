package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.session.SessionRepository
import com.khazena.khazena.feature.profile.domain.Gender
import com.khazena.khazena.feature.profile.domain.LinkedBusiness
import com.khazena.khazena.feature.profile.domain.PersonalDetails
import com.khazena.khazena.feature.profile.domain.ProfileMembership
import com.khazena.khazena.feature.profile.domain.ProfileRepository
import com.khazena.khazena.feature.profile.domain.ProfileStats
import com.khazena.khazena.feature.profile.domain.UserProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import com.khazena.khazena.feature.profile.domain.InviteRepository
import com.khazena.khazena.feature.profile.domain.PlanMember
import com.khazena.khazena.feature.profile.domain.SharedPlan
import kotlinx.datetime.LocalDate

private val text = LocalizedText("", "Sulaymaniyah", "")

val testDetails = PersonalDetails("Bandy Kamal", "b@k.com", "Google", text, text, Gender.Male)

fun testProfile(business: LinkedBusiness? = null) = UserProfile(
    details = testDetails,
    phone = "+964",
    membership = ProfileMembership(text, LocalDate(2026, 10, 12), LocalDate(2027, 10, 12)),
    stats = ProfileStats(186_500, 23, 6, 4),
    inviteSeats = 2,
    linkedBusiness = business,
)

class FakeSession : SessionRepository {
    override val isSignedIn = MutableStateFlow(true)
    override suspend fun signOut() { isSignedIn.value = false }
    override suspend fun signInAsDemoMember() { isSignedIn.value = true }
}

class FakeProfileRepository : ProfileRepository {
    var result: Result<UserProfile?, DataError> = Result.Success(testProfile())
    val saved = mutableListOf<PersonalDetails>()
    var deleted = false
    override val changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val cities = listOf(text, LocalizedText("", "Erbil", ""))
    override suspend fun getProfile() = result
    override suspend fun updateDetails(details: PersonalDetails): EmptyResult<DataError> {
        saved += details
        return Result.Success(Unit)
    }
    override suspend fun deleteAccount(): EmptyResult<DataError> {
        deleted = true
        return Result.Success(Unit)
    }
}

class FakeInvites : InviteRepository {
    val friends = MutableStateFlow(emptyList<PlanMember>())
    var shared = 0
    override val seatsLeft = friends.map { 2 - it.size }
    override val changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override suspend fun getSharedPlan(): Result<SharedPlan, DataError> = Result.Success(
        SharedPlan(
            "BANDY-7Q42", 2, text, LocalDate(2026, 10, 12), LocalDate(2027, 10, 12),
            listOf(PlanMember("Bandy Kamal", isOwner = true, joinedOn = null, visits = 23)) + friends.value,
        ),
    )
    override suspend fun onInviteShared() { shared++ }
}
