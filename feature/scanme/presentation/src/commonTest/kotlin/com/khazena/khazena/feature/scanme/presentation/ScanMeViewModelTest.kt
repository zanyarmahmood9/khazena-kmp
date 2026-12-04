package com.khazena.khazena.feature.scanme.presentation

import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.feature.scanme.domain.ConfirmedVisit
import com.khazena.khazena.feature.scanme.domain.MemberCode
import com.khazena.khazena.feature.scanme.domain.Membership
import com.khazena.khazena.feature.scanme.domain.MerchantScan
import com.khazena.khazena.feature.scanme.domain.ScanMeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class ScanMeViewModelTest {

    private val today = LocalDate(2026, 11, 30)
    private val dispatcher = UnconfinedTestDispatcher()

    private class FakeRepository(private val expiresOn: LocalDate) : ScanMeRepository {
        var codesIssued = 0
        val scanFlow = MutableSharedFlow<MerchantScan>()
        val confirmationFlow = MutableSharedFlow<ConfirmedVisit>()

        override suspend fun getMembership(): Result<Membership, DataError> =
            Result.Success(Membership("Bandy Kamal", "BK", LocalizedText("", "1-Year Premium", ""), expiresOn))

        override suspend fun getMemberCode(): Result<MemberCode, DataError> {
            codesIssued++
            return Result.Success(MemberCode("code-$codesIssued", 30.seconds))
        }

        override val scans = scanFlow
        override val confirmations = confirmationFlow
    }

    private lateinit var viewModel: ScanMeViewModel
    private val scanRepo = FakeRepository(LocalDate(2027, 11, 10))
    private val expiredRepo = FakeRepository(LocalDate(2026, 10, 12))

    // The code rotation never ends on its own, so each test cancels the ViewModel before runTest drains the scheduler.
    private fun scanTest(repository: FakeRepository, body: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        viewModel = ScanMeViewModel(repository) { today }
        backgroundScope.launch(dispatcher) { viewModel.state.collect {} }
        try {
            body()
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun activeMembershipGetsACodeThatRotates() = scanTest(FakeRepository(LocalDate(2027, 11, 10))) {
        assertEquals("code-1", viewModel.state.value.code?.code)
        assertEquals(345, viewModel.state.value.daysLeft)

        advanceTimeBy(31.seconds)
        assertEquals("code-2", viewModel.state.value.code?.code)
    }

    @Test
    fun aScanStopsTheRotation() = scanTest(scanRepo) {
        scanRepo.scanFlow.emit(MerchantScan("azmar", LocalizedText("", "Azmar Grill", ""), 30))

        assertEquals("Azmar Grill", viewModel.state.value.scan?.storeName?.en)
        advanceTimeBy(120.seconds)
        assertEquals(1, scanRepo.codesIssued)
        assertFalse(viewModel.state.value.isGeneratingCode)
    }

    @Test
    fun confirmedBillOpensTheReviewInviteUntilDismissed() = scanTest(scanRepo) {
        scanRepo.scanFlow.emit(MerchantScan("azmar", LocalizedText("", "Azmar Grill", ""), 30))
        assertFalse(viewModel.state.value.isVisitSheetOpen)

        scanRepo.confirmationFlow.emit(ConfirmedVisit("azmar", LocalizedText("", "Azmar Grill", ""), 21_000, 9_000, 30))
        assertTrue(viewModel.state.value.isVisitSheetOpen)
        assertEquals(9_000, viewModel.state.value.confirmedVisit?.savedIqd)

        viewModel.onAction(ScanMeAction.OnVisitSheetDismiss)
        assertFalse(viewModel.state.value.isVisitSheetOpen)
    }

    @Test
    fun expiredMembershipNeverGetsACode() = scanTest(expiredRepo) {
        advanceTimeBy(60.seconds)

        assertTrue(viewModel.state.value.isExpired)
        assertNull(viewModel.state.value.code)
        assertEquals(0, expiredRepo.codesIssued)
    }

    @Test
    fun lastDayStillCountsAsActive() = scanTest(FakeRepository(today)) {
        assertFalse(viewModel.state.value.isExpired)
        assertEquals("code-1", viewModel.state.value.code?.code)
    }
}
