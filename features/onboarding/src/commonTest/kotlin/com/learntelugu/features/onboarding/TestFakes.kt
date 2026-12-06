package com.learntelugu.features.onboarding

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.learntelugu.core.account.AccountApi
import com.learntelugu.core.account.AccountRepository
import com.learntelugu.core.account.SettingsDto
import com.learntelugu.core.account.UserDto
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.auth.SignInResult
import com.learntelugu.core.common.result.AppError
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.datastore.AppPreferences
import com.learntelugu.core.datastore.settings.UserSettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** A pretend backend: remembers the last saved settings, or fails when [failing] is true. */
internal class FakeAccountApi(
    var user: UserDto = UserDto(id = "u1", displayName = "Asha", email = "asha@example.com"),
    var failing: Boolean = false,
) : AccountApi {
    var saved: SettingsDto? = null

    override suspend fun me(): AppResult<UserDto> = if (failing) AppResult.Failure(AppError.Network) else AppResult.Success(user)

    override suspend fun saveSettings(body: SettingsDto): AppResult<UserDto> {
        if (failing) return AppResult.Failure(AppError.Network)
        saved = body
        user = user.copy(
            languageMode = body.languageMode,
            teluguLevel = body.teluguLevel,
            reminderTime = body.reminderTime,
            remindersEnabled = body.remindersEnabled,
            setupCompleted = true,
        )
        return AppResult.Success(user)
    }
}

internal class FakeAuth(var signedIn: Boolean = true) : AuthService {
    override suspend fun isSignedIn() = signedIn
    override suspend fun signIn(): SignInResult = SignInResult.Success.also { signedIn = true }
    override suspend fun idToken(): String? = if (signedIn) "token" else null
    override suspend fun signOut() {
        signedIn = false
    }
}

private class InMemoryDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    override val data: StateFlow<Preferences> = state

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
        transform(state.value).also { state.value = it }
}

internal class TestAccount(
    val api: FakeAccountApi = FakeAccountApi(),
    val auth: FakeAuth = FakeAuth(),
) {
    val store = UserSettingsStore(AppPreferences(InMemoryDataStore()))
    val repository = AccountRepository(api, store, auth) { "Asia/Kolkata" }
}
