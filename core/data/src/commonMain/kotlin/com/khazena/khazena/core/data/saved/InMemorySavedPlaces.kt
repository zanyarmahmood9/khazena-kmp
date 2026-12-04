package com.khazena.khazena.core.data.saved

import com.khazena.khazena.core.domain.saved.SavedPlaces
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// shortcut: starts with the demo member's six places and lives in memory. Supabase: a saved_places table keyed by member.
class InMemorySavedPlaces : SavedPlaces {
    private val _ids = MutableStateFlow(setOf("lavender", "azmar", "goizha", "iron", "shirin", "naz"))
    override val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    override fun setSaved(storeId: String, saved: Boolean) = _ids.update { if (saved) it + storeId else it - storeId }
}
