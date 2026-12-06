package com.learntelugu.features.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.learntelugu.core.account.AccountApi
import com.learntelugu.core.account.SettingsDto
import com.learntelugu.core.account.UserDto
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.common.auth.SignInResult
import com.learntelugu.core.datastore.AppPreferences
import com.learntelugu.core.datastore.settings.UserSettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAuthService(
    var signedIn: Boolean = false,
    var nextSignIn: SignInResult = SignInResult.Success,
) : AuthService {
    var signOutCalls = 0

    override suspend fun isSignedIn() = signedIn

    override suspend fun signIn(): SignInResult = nextSignIn.also { if (it == SignInResult.Success) signedIn = true }

    override suspend fun idToken(): String? = if (signedIn) "token" else null

    override suspend fun signOut() {
        signOutCalls++
        signedIn = false
    }
}

private class InMemoryDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    override val data: StateFlow<Preferences> = state

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
        transform(state.value).also { state.value = it }
}

internal fun inMemorySettingsStore() = UserSettingsStore(AppPreferences(InMemoryDataStore()))

/** Login only uses the session call; these endpoints must not be hit. */
internal object UnusedAccountApi : AccountApi {
    override suspend fun me(): AppResult<UserDto> = error("not used by login")

    override suspend fun saveSettings(body: SettingsDto): AppResult<UserDto> = error("not used by login")
}
