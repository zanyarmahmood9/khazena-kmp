package com.khazena.khazena.core.data.session

import com.khazena.khazena.core.domain.session.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// shortcut: sign-in isn't built, so the demo starts signed in as the demo member and Log out only lasts the session.
// Supabase: auth session state from supabase-kt, persisted by its own storage.
class LocalSessionRepository : SessionRepository {
    private val signedIn = MutableStateFlow(true)
    override val isSignedIn: Flow<Boolean> = signedIn.asStateFlow()

    override suspend fun signOut() {
        signedIn.value = false
    }

    override suspend fun signInAsDemoMember() {
        signedIn.value = true
    }
}
