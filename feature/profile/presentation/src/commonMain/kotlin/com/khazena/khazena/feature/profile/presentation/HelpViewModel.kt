package com.khazena.khazena.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khazena.khazena.core.domain.LocalizedText
import com.khazena.khazena.core.presentation.state.ContentLoader
import com.khazena.khazena.core.presentation.state.ContentState
import com.khazena.khazena.feature.profile.domain.FaqEntry
import com.khazena.khazena.feature.profile.domain.HelpCenter
import com.khazena.khazena.feature.profile.domain.SupportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.seconds

data class HelpState(
    val content: ContentState<HelpCenter> = ContentState(),
    val query: String = "",
    /** The first answer starts open, as on Figma 05e. */
    val expanded: Set<String> = emptySet(),
)

/** FAQs whose question or answer contains [query] in any language, case ignored. */
fun HelpCenter.matching(query: String): List<FaqEntry> {
    val q = query.trim()
    if (q.isEmpty()) return faqs
    fun LocalizedText.has() = listOf(ckb, en, ar).any { it.contains(q, ignoreCase = true) }
    return faqs.filter { it.question.has() || it.answer.has() }
}

sealed interface HelpAction {
    data object OnBack : HelpAction
    data object OnRetry : HelpAction
    data object OnRefresh : HelpAction
    data class OnQueryChange(val query: String) : HelpAction
    data class OnFaqClick(val id: String) : HelpAction
    data object OnWhatsAppClick : HelpAction
    data object OnCallClick : HelpAction
    data object OnEmailClick : HelpAction
    data object OnReportClick : HelpAction
}

class HelpViewModel(repository: SupportRepository) : ViewModel() {

    private val help = ContentLoader(scope = viewModelScope, isEmpty = { false }, onRefreshFailed = {}, fetch = repository::getHelpCenter)
    private val query = MutableStateFlow("")
    private val expanded = MutableStateFlow<Set<String>?>(null)

    val state = combine(help.state, query, expanded) { content, query, expanded ->
        val firstId = content.content.let { (it as? com.khazena.khazena.core.presentation.state.LoadState.Data)?.value?.faqs?.firstOrNull()?.id }
        HelpState(content, query, expanded ?: setOfNotNull(firstId))
    }
        .onStart { help.loadOnce() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), HelpState())

    fun onAction(action: HelpAction) {
        when (action) {
            HelpAction.OnRetry -> help.load()
            HelpAction.OnRefresh -> help.refresh()
            is HelpAction.OnQueryChange -> query.value = action.query
            is HelpAction.OnFaqClick -> expanded.update { current ->
                val open = current ?: state.value.expanded
                if (action.id in open) open - action.id else open + action.id
            }
            else -> Unit
        }
    }
}
