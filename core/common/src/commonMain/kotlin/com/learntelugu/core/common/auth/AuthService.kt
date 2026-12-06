package com.learntelugu.core.common.auth

import com.learntelugu.core.common.result.AppError

/**
 * Sign-in with the platform account provider (Google on Android). Shared code depends only on this;
 * the Android app binds the Firebase implementation when google-services.json is present.
 */
interface AuthService {
    suspend fun isSignedIn(): Boolean

    /** Shows the account picker. */
    suspend fun signIn(): SignInResult

    /** Token for the backend's `Authorization: Bearer` header, or null when signed out. */
    suspend fun idToken(): String?

    suspend fun signOut()
}

sealed interface SignInResult {
    data object Success : SignInResult
    data object Cancelled : SignInResult
    data class Failed(val error: AppError) : SignInResult
}
