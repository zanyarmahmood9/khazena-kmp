package com.khazena.khazena.core.domain.saved

import kotlinx.coroutines.flow.StateFlow

/** The places the member hearted, shared by the store page (Save) and Profile › Saved places. */
interface SavedPlaces {
    val ids: StateFlow<Set<String>>
    fun setSaved(storeId: String, saved: Boolean)
}
