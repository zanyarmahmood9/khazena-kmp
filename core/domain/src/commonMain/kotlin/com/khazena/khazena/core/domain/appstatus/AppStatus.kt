package com.khazena.khazena.core.domain.appstatus

import kotlinx.coroutines.flow.StateFlow

/** What the server says about this build, checked at launch (Figma 08a–08d). */
sealed interface AppStatus {
    data object Ok : AppStatus
    /** A newer version exists; this one still works (08b). */
    data class UpdateAvailable(val latestVersion: String) : AppStatus
    /** This version is no longer supported (08a). */
    data class UpdateRequired(val latestVersion: String) : AppStatus
    /** A planned outage; [backAt] is the server's "2:00 AM" style time (08c). */
    data class Maintenance(val backAt: String) : AppStatus
    /** The status couldn't be read and the app can't go on (08d). */
    data object Unavailable : AppStatus
}

interface AppStatusRepository {
    val status: StateFlow<AppStatus>
    suspend fun check()
    /** Debug builds step through every status from Profile to preview the 08 screens. */
    fun showNextDemoStatus()
}
