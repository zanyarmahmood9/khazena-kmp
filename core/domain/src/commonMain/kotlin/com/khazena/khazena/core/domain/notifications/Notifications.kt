package com.khazena.khazena.core.domain.notifications

import kotlinx.coroutines.flow.Flow

/** The single on/off switch in Profile; there are no per-type settings. */
interface NotificationPreferences {
    val enabled: Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)
}

/** Unread in-app notifications, for the bell badges outside the notifications feature. */
interface UnreadNotifications {
    val unreadCount: Flow<Int>
}
