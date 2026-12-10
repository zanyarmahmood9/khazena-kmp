package com.khazena.khazena.feature.profile.data

import com.khazena.khazena.core.data.demo.demoResult
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.feature.profile.domain.InviteRepository
import com.khazena.khazena.feature.profile.domain.PlanMember
import com.khazena.khazena.feature.profile.domain.SharedPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlin.time.Duration.Companion.seconds

// shortcut: in-memory plan; sharing the link makes a demo friend join a few seconds later, so both invite states
// (Figma 05f and 05f·B) can be seen. Supabase: plan_members rows, filled when someone redeems the code.
class FakeInviteRepository(private val demo: DemoDataSettings) : InviteRepository {

    private val scope = CoroutineScope(SupervisorJob())
    private val friends = MutableStateFlow(emptyList<PlanMember>())

    override val seatsLeft: Flow<Int> = friends.map { (SEATS - it.size).coerceAtLeast(0) }
    override val changes: Flow<Unit> = friends.drop(1).map { }

    override suspend fun getSharedPlan(): Result<SharedPlan, DataError> {
        val plan = SharedPlan(
            code = "BANDY-7Q42",
            seats = SEATS,
            plan = LocalizedText(ckb = "پریمیۆمی ساڵانە", en = "1-Year Premium", ar = "بريميوم سنوي"),
            startedOn = LocalDate(2026, 10, 12),
            endsOn = LocalDate(2027, 10, 12),
            members = listOf(Owner) + friends.value,
        )
        return demo.demoResult(plan.copy(members = listOf(Owner))) { plan }
    }

    override suspend fun onInviteShared() {
        if (friends.value.isNotEmpty()) return
        scope.launch {
            delay(JOIN_DELAY)
            friends.value = listOf(PlanMember("Sara Dlshad", isOwner = false, joinedOn = LocalDate(2026, 11, 2), visits = 4))
        }
    }
}

private const val SEATS = 2
private val JOIN_DELAY = 4.seconds
private val Owner = PlanMember("Bandy Kamal", isOwner = true, joinedOn = null, visits = 23)
