package com.khazena.khazena.feature.wallet.presentation

import kotlinx.coroutines.flow.emptyFlow
import androidx.lifecycle.SavedStateHandle
import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.wallet.domain.PaymentReceipt
import com.khazena.khazena.feature.wallet.domain.ReceiptLine
import com.khazena.khazena.feature.wallet.domain.OrderHistory
import com.khazena.khazena.feature.wallet.domain.Visit
import com.khazena.khazena.feature.wallet.domain.VisitCategory
import com.khazena.khazena.feature.wallet.domain.Wallet
import com.khazena.khazena.feature.wallet.domain.WalletMembership
import com.khazena.khazena.feature.wallet.domain.WalletRepository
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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class WalletViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val text = LocalizedText("", "x", "")

    private val visit = Visit(
        "v1", "azmar", text, "photo_azmar", LocalDate(2026, 11, 1), text, VisitCategory("food", text), text, text, 30,
        listOf(ReceiptLine(text, 18_000), ReceiptLine(text, 12_000)), text, "R-1", "Hemn",
    )

    private val wallet = Wallet(
        WalletMembership("Bandy", "KZ-1", text, LocalDate(2026, 10, 12), LocalDate(2027, 10, 12), null),
        186_500, 75_000, emptyList(), 23, 11, 24, listOf(visit), emptyList(),
    )

    private inner class FakeWallet : WalletRepository {
        var fail = true
        override val membershipChanges = emptyFlow<Unit>()
        override suspend fun getWallet(): Result<Wallet, DataError> =
            if (fail) Result.Error(DataError.Network.NO_INTERNET) else Result.Success(wallet)
        override suspend fun getVisit(id: String): Result<Visit, DataError> =
            if (id == visit.id) Result.Success(visit) else Result.Error(DataError.Network.NOT_FOUND)
        override suspend fun getOrderHistory(): Result<OrderHistory, DataError> = Result.Success(OrderHistory(1, 9_000, 21_000, listOf(visit)))
        override suspend fun getPayment(id: String): Result<PaymentReceipt, DataError> = Result.Error(DataError.Network.NOT_FOUND)
    }

    private val repository = FakeWallet()

    private fun walletTest(body: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        body()
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun retryAfterAFailedLoadShowsTheWallet() = walletTest {
        val viewModel = WalletViewModel(repository) { LocalDate(2026, 11, 1) }
        backgroundScope.launch(dispatcher) { viewModel.state.collect {} }
        assertIs<LoadState.Error>(viewModel.state.value.content.content)

        repository.fail = false
        viewModel.onAction(WalletAction.OnRetry)

        assertEquals(wallet, (viewModel.state.value.content.content as LoadState.Data).value)
        assertEquals(LocalDate(2026, 11, 1), viewModel.state.value.today)
    }

    @Test
    fun visitReceiptLoadsTheVisitFromItsRoute() = walletTest {
        val viewModel = VisitReceiptViewModel(repository, SavedStateHandle(mapOf("visitId" to "v1")))
        backgroundScope.launch(dispatcher) { viewModel.state.collect {} }

        val loaded = (viewModel.state.value.content as LoadState.Data).value
        assertEquals(30_000, loaded.subtotalIqd)
        assertEquals(9_000, loaded.savedIqd)
        assertEquals(21_000, loaded.paidIqd)
    }

    @Test
    fun unknownPaymentShowsAnError() = walletTest {
        val viewModel = PaymentReceiptViewModel(repository, SavedStateHandle(mapOf("paymentId" to "nope")))
        backgroundScope.launch(dispatcher) { viewModel.state.collect {} }

        assertIs<LoadState.Error>(viewModel.state.value.content)
    }

    @Test
    fun membershipCountsDaysAndProgress() {
        val membership = wallet.membership
        assertEquals(345, membership.daysLeft(LocalDate(2026, 11, 1)))
        assertEquals(-20, membership.copy(expiresOn = LocalDate(2026, 10, 12)).daysLeft(LocalDate(2026, 11, 1)))
        assertEquals(0f, membership.progress(LocalDate(2026, 1, 1)))
        assertEquals(1f, membership.progress(LocalDate(2028, 1, 1)))
    }

    @Test
    fun numbersReadLikeTheDesign() {
        assertEquals("2.5", planMultiple(186_500, 75_000))
        assertEquals("2", planMultiple(150_000, 75_000))
        assertEquals("33.5k", compactIqd(33_500))
        assertEquals("21k", compactIqd(21_000))
    }

    @Test
    fun historyGroupsByMonthAndFiltersByCategory() {
        val food = VisitCategory("food", text)
        val beauty = VisitCategory("beauty", text)
        val history = OrderHistory(
            3, 0, 0,
            listOf(
                visit.copy(id = "a", date = LocalDate(2026, 11, 1), category = food),
                visit.copy(id = "b", date = LocalDate(2026, 10, 28), category = beauty),
                visit.copy(id = "c", date = LocalDate(2026, 10, 2), category = food),
            ),
        )
        assertEquals(listOf(food, beauty), history.categories)
        assertEquals(listOf(listOf("a"), listOf("b", "c")), history.months(null).map { m -> m.visits.map { it.id } })
        assertEquals(listOf(9_000L), history.months(null).take(1).map { it.savedIqd })
        assertEquals(listOf(listOf("a"), listOf("c")), history.months("food").map { m -> m.visits.map { it.id } })
    }
}
