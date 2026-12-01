package com.khazena.khazena.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.profile.domain.InviteRepository
import com.khazena.khazena.feature.profile.domain.SharedPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

data class InviteState(
    val content: ContentState<SharedPlan> = ContentState(),
    val today: LocalDate = LocalDate(1970, 1, 1),
    val isSharing: Boolean = false,
)

sealed interface InviteAction {
    data object OnBack : InviteAction
    data object OnRetry : InviteAction
    data object OnRefresh : InviteAction
    data object OnCopyCode : InviteAction
    data object OnShareClick : InviteAction
    data object OnShareDismiss : InviteAction
}

class InviteViewModel(
    private val repository: InviteRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {

    private val plan = ContentLoader(scope = viewModelScope, isEmpty = { false }, onRefreshFailed = {}, fetch = repository::getSharedPlan)
    private val sharing = MutableStateFlow(false)

    init {
        // A friend joining switches the page to the shared-plan view (Figma 05f·B) without a spinner.
        viewModelScope.launch { repository.changes.collect { plan.refresh() } }
    }

    val state = combine(plan.state, sharing) { content, sharing -> InviteState(content, today(), sharing) }
        .onStart { plan.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), InviteState())

    fun onAction(action: InviteAction) {
        when (action) {
            InviteAction.OnRetry -> plan.load()
            InviteAction.OnRefresh -> plan.refresh()
            InviteAction.OnShareClick -> {
                sharing.value = true
                viewModelScope.launch { repository.onInviteShared() }
            }
            InviteAction.OnShareDismiss -> sharing.value = false
            InviteAction.OnBack, InviteAction.OnCopyCode -> Unit
        }
    }
}
