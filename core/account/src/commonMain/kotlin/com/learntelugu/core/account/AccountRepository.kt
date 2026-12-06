package com.learntelugu.core.account

import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.common.result.map
import com.learntelugu.core.common.result.onSuccess
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.UserSettingsStore
import com.learntelugu.core.datastore.settings.VoiceSpeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.TimeZone

/** What the Profile screen shows. */
data class Profile(
    val displayName: String,
    val email: String,
    val settings: LearningSettings,
    val voiceSpeed: VoiceSpeed,
)

/**
 * The signed-in learner's account. The backend is the source of truth for settings; the phone keeps a
 * copy (in [UserSettingsStore]) so screens work offline and the splash can route without the network.
 */
class AccountRepository(
    private val api: AccountApi,
    private val store: UserSettingsStore,
    private val auth: AuthService,
    private val timeZoneId: () -> String,
) {
    val profile: Flow<Profile> = combine(store.displayName, store.email, store.settings, store.voiceSpeed) {
            name, email, settings, voice ->
        Profile(name, email, settings, voice)
    }

    /** Stores what the backend returned: name and email, and the settings once Setup was done. */
    suspend fun applyServerUser(user: UserDto) {
        store.setAccountInfo(user.displayName, user.email)
        if (user.setupCompleted) store.completeSetup(user.toSettings())
    }

    /** Reloads the account from `GET /v1/me`. */
    suspend fun refresh(): AppResult<Unit> = api.me().onSuccess { applyServerUser(it) }.map { }

    /** Saves to the backend, then on the phone. On failure nothing changes on the phone. */
    suspend fun saveSettings(settings: LearningSettings): AppResult<Unit> =
        api.saveSettings(settings.toDto(timeZoneId())).onSuccess { applyServerUser(it) }.map { }

    suspend fun setVoiceSpeed(speed: VoiceSpeed) = store.setVoiceSpeed(speed)

    /** Signs out of Google/Firebase and forgets this account on the phone (Welcome stays seen). */
    suspend fun signOut() {
        auth.signOut()
        store.clearAccount()
    }

    companion object {
        fun systemTimeZoneId(): String = TimeZone.currentSystemDefault().id
    }
}
