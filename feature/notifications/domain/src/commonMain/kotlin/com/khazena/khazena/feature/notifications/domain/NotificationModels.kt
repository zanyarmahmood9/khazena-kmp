package com.khazena.khazena.feature.notifications.domain

import com.khazena.khazena.core.domain.DataError
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.domain.Result
import com.khazena.khazena.core.domain.notifications.UnreadNotifications

enum class NotificationKind { Saving, Visit, Deal, Membership, Review, Tip, Receipt }

/** The chips on Figma 09a; tips only show under All. */
enum class NotificationFilter(val kinds: Set<NotificationKind>) {
    All(NotificationKind.entries.toSet()),
    Savings(setOf(NotificationKind.Saving)),
    Visits(setOf(NotificationKind.Visit, NotificationKind.Review)),
    Deals(setOf(NotificationKind.Deal)),
    Membership(setOf(NotificationKind.Membership, NotificationKind.Receipt)),
}

enum class NotificationGroup { Today, ThisWeek, Earlier }

sealed interface NotificationTarget {
    data class RateVisit(val storeId: String) : NotificationTarget
    data class VisitReceipt(val visitId: String) : NotificationTarget
    data class Store(val storeId: String) : NotificationTarget
    data class PaymentReceipt(val paymentId: String) : NotificationTarget
}

data class AppNotification(
    val id: String,
    val kind: NotificationKind,
    val group: NotificationGroup,
    val title: LocalizedText,
    val body: LocalizedText,
    val timeLabel: LocalizedText,
    val unread: Boolean,
    val target: NotificationTarget?,
    /** The new member discount on a Deal, shown as its "SAVE 30%" tag (Figma 09a). */
    val dealPercent: Int? = null,
)

data class WeeklySavings(val savedIqd: Long, val visits: Int, val stores: Int)

data class NotificationFeed(val weekly: WeeklySavings?, val items: List<AppNotification>)

interface NotificationsRepository : UnreadNotifications {
    suspend fun getFeed(): Result<NotificationFeed, DataError>
    suspend fun markRead(id: String)
    suspend fun markAllRead()
}
