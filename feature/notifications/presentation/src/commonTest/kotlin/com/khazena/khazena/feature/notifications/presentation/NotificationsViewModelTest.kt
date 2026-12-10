package com.khazena.khazena.feature.notifications.presentation

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.presentation.state.LoadState
import com.khazena.khazena.feature.notifications.domain.AppNotification
import com.khazena.khazena.feature.notifications.domain.NotificationFeed
import com.khazena.khazena.feature.notifications.domain.NotificationFilter
import com.khazena.khazena.feature.notifications.domain.NotificationGroup
import com.khazena.khazena.feature.notifications.domain.NotificationKind
import com.khazena.khazena.feature.notifications.domain.NotificationsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val text = LocalizedText("", "x", "")

    private fun item(id: String, kind: NotificationKind, unread: Boolean) =
        AppNotification(id, kind, NotificationGroup.Today, text, text, text, unread, null)

    private inner class FakeRepository : NotificationsRepository {
        var items = listOf(
            item("saved", NotificationKind.Saving, unread = true),
            item("deal", NotificationKind.Deal, unread = true),
            item("tip", NotificationKind.Tip, unread = false),
        )
        val read = MutableStateFlow(emptySet<String>())
        override val unreadCount = read.map { read -> items.count { it.unread && it.id !in read } }
        override suspend fun getFeed(): Result<NotificationFeed, DataError> = Result.Success(NotificationFeed(null, items))
        override suspend fun markRead(id: String) { read.value += id }
        override suspend fun markAllRead() { read.value += items.map { it.id } }
    }

    private class FakePreferences : NotificationPreferences {
        override val enabled = MutableStateFlow(true)
        override suspend fun setEnabled(enabled: Boolean) { this.enabled.value = enabled }
    }

    private val repository = FakeRepository()
    private val preferences = FakePreferences()
    private lateinit var viewModel: NotificationsViewModel

    private fun notificationsTest(body: suspend TestScope.() -> Unit) = runTest(dispatcher) {
        Dispatchers.setMain(dispatcher)
        viewModel = NotificationsViewModel(repository, preferences)
        backgroundScope.launch(dispatcher) { viewModel.state.collect {} }
        body()
    }

    private val feed get() = (viewModel.state.value.content.content as LoadState.Data).value

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun markAllReadClearsEveryDotAndTheBadge() = notificationsTest {
        assertEquals(2, feed.unreadCount)

        viewModel.onAction(NotificationsAction.OnMarkAllRead)

        assertEquals(0, feed.unreadCount)
        assertEquals(setOf("saved", "deal", "tip"), repository.read.value)
    }

    @Test
    fun openingOneMarksOnlyThatOneRead() = notificationsTest {
        viewModel.onAction(NotificationsAction.OnNotificationClick("deal", null))

        assertEquals(listOf("saved"), feed.items.filter { it.unread }.map { it.id })
    }

    @Test
    fun filtersKeepOnlyTheirKinds() = notificationsTest {
        viewModel.onAction(NotificationsAction.OnFilterClick(NotificationFilter.Deals))

        assertEquals(listOf("deal"), feed.visible(viewModel.state.value.filter).map { it.id })
        // Tips only show under All.
        assertEquals(3, feed.visible(NotificationFilter.All).size)
    }

    @Test
    fun emptyInboxIsEmptyAndPushStateFollowsTheSwitch() = notificationsTest {
        repository.items = emptyList()
        viewModel.onAction(NotificationsAction.OnRetry)
        assertIs<LoadState.Empty>(viewModel.state.value.content.content)

        preferences.enabled.value = false
        assertFalse(viewModel.state.value.pushEnabled)
    }
}
