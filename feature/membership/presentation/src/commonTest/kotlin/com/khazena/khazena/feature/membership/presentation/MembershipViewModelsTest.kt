package com.khazena.khazena.feature.membership.presentation

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.EmptyResult
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.feature.membership.domain.ActiveMembership
import com.khazena.khazena.feature.membership.domain.Invoice
import com.khazena.khazena.feature.membership.domain.MembershipPlan
import com.khazena.khazena.feature.membership.domain.MembershipRepository
import com.khazena.khazena.feature.membership.domain.PendingInvoice
import com.khazena.khazena.feature.membership.domain.SharedPlanInvite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MembershipViewModelsTest {

    private val dispatcher = StandardTestDispatcher()
    private val text = LocalizedText("", "Plan", "")
    private val year = MembershipPlan("year", text, text, 12, 75_000, 150_000, isBestValue = true)
    private val half = MembershipPlan("half", text, text, 6, 45_000, 60_000, isBestValue = false)

    private inner class FakeRepository : MembershipRepository {
        val paid = mutableListOf<String>()
        val lookups = mutableListOf<String>()
        override val isActive = flowOf(false)
        override suspend fun getPlans(): Result<List<MembershipPlan>, DataError> = Result.Success(listOf(half, year))
        override suspend fun payWithFib(planId: String): Result<ActiveMembership, DataError> {
            paid += planId
            return Result.Success(ActiveMembership("Bandy", "KZ", text, LocalDate(2027, 1, 1), 365, 75_000, "T", null, null))
        }
        override suspend fun createInvoice(planId: String): Result<Invoice, DataError> = Result.Error(DataError.Network.UNKNOWN)
        override suspend fun submitInvoice(invoiceNumber: String): EmptyResult<DataError> = Result.Success(Unit)
        override suspend fun getPendingInvoice(): Result<PendingInvoice, DataError> = Result.Error(DataError.Network.NOT_FOUND)
        override suspend fun findInvite(code: String): Result<SharedPlanInvite, DataError> {
            lookups += code
            return if (code == "ROZH-7Q42") {
                Result.Success(SharedPlanInvite(code, "Rozh Ahmed", text, LocalDate(2027, 1, 1), 300, listOf("Rozh Ahmed"), 2))
            } else {
                Result.Error(DataError.Network.NOT_FOUND)
            }
        }
        override suspend fun joinSharedPlan(code: String): Result<ActiveMembership, DataError> = Result.Error(DataError.Network.UNKNOWN)
        override suspend fun getMembership(): Result<ActiveMembership?, DataError> = Result.Success(null)
    }

    private val repository = FakeRepository()

    private fun membershipTest(body: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        body()
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun bestValuePlanIsPreselectedButPayWaitsForTheTerms() = membershipTest {
        val viewModel = PlansViewModel(repository)
        advanceUntilIdle()
        assertEquals("year", viewModel.state.value.selectedId)
        assertFalse(viewModel.state.value.canPay)

        viewModel.onAction(PlansAction.OnPayClick)
        advanceUntilIdle()
        assertTrue(repository.paid.isEmpty())

        viewModel.onAction(PlansAction.OnTermsChange(true))
        viewModel.onAction(PlansAction.OnPlanClick("half"))
        viewModel.onAction(PlansAction.OnPayClick)
        advanceUntilIdle()
        assertEquals(listOf("half"), repository.paid)
    }

    @Test
    fun inviteCodeIsLookedUpOnceTypingPauses() = membershipTest {
        val viewModel = JoinPlanViewModel(repository)
        viewModel.onCodeChange("rozh-7q4")
        advanceTimeBy(100)
        viewModel.onCodeChange("rozh-7q42")
        assertIs<InviteLookup.Checking>(viewModel.state.value.lookup)
        advanceUntilIdle()

        assertEquals(listOf("ROZH-7Q42"), repository.lookups)
        assertIs<InviteLookup.Found>(viewModel.state.value.lookup)
    }

    @Test
    fun unknownCodeFailsAndShortCodesAreNotLookedUp() = membershipTest {
        val viewModel = JoinPlanViewModel(repository)
        viewModel.onCodeChange("ABC")
        advanceUntilIdle()
        assertIs<InviteLookup.Idle>(viewModel.state.value.lookup)

        viewModel.onCodeChange("NOPE-1234")
        advanceUntilIdle()
        assertIs<InviteLookup.Failed>(viewModel.state.value.lookup)
        assertEquals(listOf("NOPE-1234"), repository.lookups)
    }
}
