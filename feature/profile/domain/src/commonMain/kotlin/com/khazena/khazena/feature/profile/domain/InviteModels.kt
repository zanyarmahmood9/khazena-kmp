package com.khazena.khazena.feature.profile.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

data class PlanMember(val name: String, val isOwner: Boolean, val joinedOn: LocalDate?, val visits: Int) {
    val initials: String get() = name.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
}

/** A Premium plan the owner shares with up to [seats] friends (Figma 05f and 05f·B). [members] starts with the owner. */
data class SharedPlan(
    val code: String,
    val seats: Int,
    val plan: LocalizedText,
    val startedOn: LocalDate,
    val endsOn: LocalDate,
    val members: List<PlanMember>,
) {
    val friends: List<PlanMember> get() = members.filterNot { it.isOwner }
    val seatsLeft: Int get() = (seats - friends.size).coerceAtLeast(0)
}

interface InviteRepository {
    /** Free seats on the plan, for the Invite friends badge on Profile. */
    val seatsLeft: Flow<Int>
    /** Emits when someone joins, so an open invite screen reloads. */
    val changes: Flow<Unit>
    suspend fun getSharedPlan(): Result<SharedPlan, DataError>
    /** The owner shared their link; lets the backend (or the demo) know. */
    suspend fun onInviteShared()
}
