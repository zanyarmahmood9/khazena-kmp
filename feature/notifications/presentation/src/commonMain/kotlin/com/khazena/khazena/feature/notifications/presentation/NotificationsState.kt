package com.khazena.khazena.feature.notifications.presentation

import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.notifications.domain.AppNotification
import com.khazena.khazena.feature.notifications.domain.NotificationFeed
import com.khazena.khazena.feature.notifications.domain.NotificationFilter
import com.khazena.khazena.feature.notifications.domain.NotificationTarget

data class NotificationsState(
    val content: ContentState<NotificationFeed> = ContentState(),
    val filter: NotificationFilter = NotificationFilter.All,
    val pushEnabled: Boolean = true,
)

val NotificationFeed.unreadCount: Int get() = items.count { it.unread }

fun NotificationFeed.visible(filter: NotificationFilter): List<AppNotification> = items.filter { it.kind in filter.kinds }

sealed interface NotificationsAction {
    data object OnBack : NotificationsAction
    data object OnRetry : NotificationsAction
    data object OnRefresh : NotificationsAction
    data object OnMarkAllRead : NotificationsAction
    data object OnExploreClick : NotificationsAction
    data class OnFilterClick(val filter: NotificationFilter) : NotificationsAction
    data class OnNotificationClick(val id: String, val target: NotificationTarget?) : NotificationsAction
}
