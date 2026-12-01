package com.khazena.khazena.core.domain.session

import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val isSignedIn: Flow<Boolean>
    suspend fun signOut()
    /** Debug only, until real sign-in exists: puts the demo member back. */
    suspend fun signInAsDemoMember()
}
