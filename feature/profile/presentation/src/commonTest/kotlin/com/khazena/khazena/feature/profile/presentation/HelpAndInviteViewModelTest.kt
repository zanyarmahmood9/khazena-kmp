package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.profile.domain.FaqEntry
import com.khazena.khazena.feature.profile.domain.HelpCenter
import com.khazena.khazena.feature.profile.domain.PlanMember
import com.khazena.khazena.feature.profile.domain.SupportContacts
import com.khazena.khazena.feature.profile.domain.SupportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HelpAndInviteViewModelTest {

    private fun faq(id: String, q: String, a: String) = FaqEntry(id, LocalizedText("", q, ""), LocalizedText("", a, ""))

    private val help = HelpCenter(
        SupportContacts("+964", "+964", "9 AM – 10 PM", "s@k.app"),
        listOf(faq("use", "How do I use my discount?", "Show your QR"), faq("qr", "Why was my QR not accepted?", "Screenshots won’t work")),
    )

    private val support = object : SupportRepository {
        override suspend fun getHelpCenter(): Result<HelpCenter, DataError> = Result.Success(help)
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun searchMatchesQuestionsAndAnswersIgnoringCase() {
        assertEquals(listOf("use", "qr"), help.matching("  ").map { it.id })
        assertEquals(listOf("use", "qr"), help.matching("qr").map { it.id })
        assertEquals(listOf("qr"), help.matching("SCREENSHOT").map { it.id })
        assertTrue(help.matching("refund").isEmpty())
    }

    @Test
    fun firstAnswerStartsOpenAndTogglesIndependently() = runTest {
        val viewModel = HelpViewModel(support)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        assertEquals(setOf("use"), viewModel.state.value.expanded)

        viewModel.onAction(HelpAction.OnFaqClick("qr"))
        assertEquals(setOf("use", "qr"), viewModel.state.value.expanded)
        viewModel.onAction(HelpAction.OnFaqClick("use"))
        assertEquals(setOf("qr"), viewModel.state.value.expanded)
    }

    @Test
    fun sharingTellsTheRepositoryAndAJoinReloadsThePlan() = runTest {
        val invites = FakeInvites()
        val viewModel = InviteViewModel(invites) { LocalDate(2026, 11, 1) }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        assertEquals(2, (viewModel.state.value.content.content as LoadState.Data).value.seatsLeft)

        viewModel.onAction(InviteAction.OnShareClick)
        assertTrue(viewModel.state.value.isSharing)
        assertEquals(1, invites.shared)

        invites.friends.value = listOf(PlanMember("Sara Dlshad", isOwner = false, joinedOn = LocalDate(2026, 11, 2), visits = 4))
        invites.changes.emit(Unit)
        val plan = (viewModel.state.value.content.content as LoadState.Data).value
        assertEquals(listOf("Sara Dlshad"), plan.friends.map { it.name })
        assertEquals(1, plan.seatsLeft)
    }
}
