package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.feature.profile.domain.LinkedBusiness
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteAccountViewModelTest {

    private val repository = FakeProfileRepository()
    private val session = FakeSession()
    private val events = mutableListOf<DeleteAccountEvent>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): DeleteAccountViewModel =
        DeleteAccountViewModel(repository, session) { LocalDate(2026, 11, 1) }.also { vm ->
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.eventFlow.collect { events += it } }
        }

    @Test
    fun nothingIsDeletedUntilTheBoxIsTicked() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DeleteAccountAction.OnDeleteClick)
        assertFalse(repository.deleted)

        viewModel.onAction(DeleteAccountAction.OnConfirmChange(true))
        viewModel.onAction(DeleteAccountAction.OnDeleteClick)
        assertTrue(repository.deleted)
        assertEquals(listOf<DeleteAccountEvent>(DeleteAccountEvent.Deleted("Bandy")), events)
    }

    @Test
    fun aLinkedBusinessIsWarnedAboutFirst() = runTest {
        repository.result = Result.Success(testProfile(LinkedBusiness(LocalizedText("", "Azmar Grill", ""), 4.8, 126, 30)))
        val viewModel = viewModel()
        viewModel.onAction(DeleteAccountAction.OnConfirmChange(true))
        viewModel.onAction(DeleteAccountAction.OnDeleteClick)

        assertTrue(viewModel.state.value.isBusinessWarningOpen)
        assertFalse(repository.deleted)

        viewModel.onAction(DeleteAccountAction.OnConfirmDeleteBoth)
        assertTrue(repository.deleted)
        assertFalse(viewModel.state.value.isBusinessWarningOpen)
    }

    @Test
    fun logOutInsteadKeepsTheAccount() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(DeleteAccountAction.OnLogOutInsteadClick)

        assertFalse(session.isSignedIn.value)
        assertFalse(repository.deleted)
        assertEquals(listOf<DeleteAccountEvent>(DeleteAccountEvent.LoggedOut), events)
    }
}
