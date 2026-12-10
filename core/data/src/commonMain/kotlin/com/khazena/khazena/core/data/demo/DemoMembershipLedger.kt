package com.khazena.khazena.core.data.demo

import com.khazena.khazena.core.domain.LocalizedText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A plan that started today and runs for [days]; [sharedBy] is the owner when it came from an invite code. */
data class DemoActivePlan(val plan: LocalizedText, val days: Int, val sharedBy: String? = null)

// shortcut: lets the fake membership repository switch Scan Me and Wallet to an active plan without the features
// depending on each other. In memory only; delete once the membership comes from the API.
class DemoMembershipLedger {
    private val _plan = MutableStateFlow<DemoActivePlan?>(null)
    val plan: StateFlow<DemoActivePlan?> = _plan.asStateFlow()

    fun activate(plan: DemoActivePlan) {
        _plan.value = plan
    }
}
