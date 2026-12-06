package com.learntelugu.auth

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.auth.SignInResult
import com.learntelugu.core.common.result.AppError
import com.learntelugu.core.datastore.AppPreferences

/**
 * Debug builds without Firebase: signs in instantly as a fixed test account. Works with the backend's
 * `AUTH_MODE=dev`, which accepts tokens shaped like `dev:<name>`.
 */
internal class DevAuthService(private val prefs: AppPreferences) : AuthService {
    override suspend fun isSignedIn(): Boolean = prefs.get(SIGNED_IN, false)

    override suspend fun signIn(): SignInResult {
        prefs.set(SIGNED_IN, true)
        return SignInResult.Success
    }

    override suspend fun idToken(): String? = if (isSignedIn()) DEV_TOKEN else null

    override suspend fun signOut() = prefs.remove(SIGNED_IN)

    private companion object {
        val SIGNED_IN = booleanPreferencesKey("dev_signed_in")
        const val DEV_TOKEN = "dev:learner"
    }
}

/** Release builds without Firebase: sign-in is not configured. */
internal object UnavailableAuthService : AuthService {
    override suspend fun isSignedIn() = false

    override suspend fun signIn() = SignInResult.Failed(AppError.Unknown(IllegalStateException("Sign-in is not configured")))

    override suspend fun idToken(): String? = null

    override suspend fun signOut() = Unit
}
