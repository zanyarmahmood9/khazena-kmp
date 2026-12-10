package com.khazena.khazena.feature.profile.presentation

import com.khazena.khazena.feature.profile.domain.Gender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PersonalDetailsViewModelTest {

    private val repository = FakeProfileRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun saveIsOnlyOfferedOnceSomethingChanged() = runTest {
        val viewModel = PersonalDetailsViewModel(repository)
        assertFalse(viewModel.state.value.canSave)

        viewModel.onAction(PersonalDetailsAction.OnNameChange("  "))
        assertFalse(viewModel.state.value.canSave)

        viewModel.onAction(PersonalDetailsAction.OnGenderPick(Gender.Female))
        assertFalse(viewModel.state.value.canSave)

        viewModel.onAction(PersonalDetailsAction.OnNameChange("Bandy K."))
        assertTrue(viewModel.state.value.canSave)
    }

    @Test
    fun savingStoresTrimmedDetailsAndReportsSaved() = runTest {
        val viewModel = PersonalDetailsViewModel(repository)
        val events = mutableListOf<PersonalDetailsEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.eventFlow.collect { events += it } }

        viewModel.onAction(PersonalDetailsAction.OnNameChange(" Bandy K. "))
        viewModel.onAction(PersonalDetailsAction.OnGenderPick(Gender.Female))
        viewModel.onAction(PersonalDetailsAction.OnSaveClick)

        assertEquals(testDetails.copy(fullName = "Bandy K.", gender = Gender.Female), repository.saved.single())
        assertEquals(listOf<PersonalDetailsEvent>(PersonalDetailsEvent.Saved), events)
        assertFalse(viewModel.state.value.canSave)
    }
}
