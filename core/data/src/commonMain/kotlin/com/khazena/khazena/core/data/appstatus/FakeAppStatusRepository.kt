package com.khazena.khazena.core.data.appstatus

import com.khazena.khazena.core.domain.appstatus.AppStatus
import com.khazena.khazena.core.domain.appstatus.AppStatusRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// shortcut: always Ok until there's a backend. Supabase: an app_config row with min/latest version and a maintenance flag.
class FakeAppStatusRepository : AppStatusRepository {
    private val _status = MutableStateFlow<AppStatus>(AppStatus.Ok)
    override val status: StateFlow<AppStatus> = _status.asStateFlow()

    // A check after maintenance or an outage finds the app back up.
    override suspend fun check() {
        if (_status.value is AppStatus.Maintenance || _status.value == AppStatus.Unavailable) _status.value = AppStatus.Ok
    }

    // Steps on from the last preview, not the current status, since closing a preview resets it to Ok.
    private var demoIndex = 0

    override fun showNextDemoStatus() {
        // The blocking update comes last; restart the app to clear it.
        val previews = listOf(AppStatus.UpdateAvailable("1.2"), AppStatus.Maintenance("2:00"), AppStatus.Unavailable, AppStatus.UpdateRequired("1.2"))
        _status.value = previews[demoIndex % previews.size]
        demoIndex++
    }
}
