package com.khazena.khazena.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.demo.DemoDataMode
import com.khazena.khazena.core.domain.demo.DemoDataSettings
import com.khazena.khazena.core.domain.language.LanguageRepository
import com.khazena.khazena.core.domain.notifications.NotificationPreferences
import com.khazena.khazena.core.domain.session.SessionRepository
import com.khazena.khazena.core.presentation.UiText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.feature.profile.domain.InviteRepository
import com.khazena.khazena.feature.profile.domain.ProfileRepository
import khazena.feature.profile.presentation.generated.resources.Res
import khazena.feature.profile.presentation.generated.resources.logged_out
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

class ProfileViewModel(
    private val languageRepository: LanguageRepository,
    profileRepository: ProfileRepository,
    private val demoDataSettings: DemoDataSettings,
    private val notificationPreferences: NotificationPreferences,
    private val session: SessionRepository,
    invites: InviteRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val eventChannel = Channel<ProfileEvent>()
    val events = eventChannel.receiveAsFlow()

    private val sheet = MutableStateFlow(ProfileState())

    private val profile = ContentLoader(
        scope = viewModelScope,
        isEmpty = { it == null },
        onRefreshFailed = { eventChannel.send(ProfileEvent.ShowMessage(it)) },
        fetch = profileRepository::getProfile,
    )

    init {
        // Saved details, log out and sign in all change what this tab shows.
        viewModelScope.launch { profileRepository.changes.collect { profile.load() } }
    }

    val state = combine(
        combine(languageRepository.language, sheet, profile.state, ::Triple),
        demoDataSettings.mode,
        notificationPreferences.enabled,
        combine(session.isSignedIn, invites.seatsLeft, ::Pair),
    ) { (language, sheet, profile), mode, notifications, (signedIn, seatsLeft) ->
        sheet.copy(
            profile = profile,
            today = today(),
            language = language,
            pickedLanguage = sheet.pickedLanguage ?: language,
            demoMode = mode,
            notificationsEnabled = notifications,
            isSignedIn = signedIn,
            inviteSeatsLeft = seatsLeft,
        )
    }
        .onStart { profile.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), ProfileState())

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.OnRetry -> profile.load()
            ProfileAction.OnRefresh -> profile.refresh()
            ProfileAction.OnLanguageClick -> sheet.update { it.copy(isLanguageSheetOpen = true, pickedLanguage = null) }
            is ProfileAction.OnPickLanguage -> sheet.update { it.copy(pickedLanguage = action.language) }
            ProfileAction.OnDismissLanguageSheet -> sheet.update { it.copy(isLanguageSheetOpen = false, pickedLanguage = null) }
            ProfileAction.OnApplyLanguage -> {
                val picked = state.value.pickedLanguage ?: return
                sheet.update { it.copy(isLanguageSheetOpen = false, pickedLanguage = null) }
                viewModelScope.launch { languageRepository.setLanguage(picked) }
            }
            ProfileAction.OnDemoModeClick -> {
                val modes = DemoDataMode.entries
                demoDataSettings.setMode(modes[(demoDataSettings.mode.value.ordinal + 1) % modes.size])
            }
            ProfileAction.OnDemoSessionClick -> viewModelScope.launch {
                if (session.isSignedIn.first()) session.signOut() else session.signInAsDemoMember()
            }
            is ProfileAction.OnNotificationsToggle -> viewModelScope.launch { notificationPreferences.setEnabled(action.enabled) }
            ProfileAction.OnLogOutClick -> viewModelScope.launch {
                session.signOut()
                eventChannel.send(ProfileEvent.ShowMessage(UiText.Resource(Res.string.logged_out)))
            }
            else -> Unit
        }
    }
}
