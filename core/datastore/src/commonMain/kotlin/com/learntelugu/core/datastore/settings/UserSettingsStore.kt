package com.learntelugu.core.datastore.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.learntelugu.core.datastore.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * First-run state and the learner's settings, kept on the phone so the app can pick its start screen
 * without the network. The backend is the source of truth once `PUT /v1/settings` exists.
 */
class UserSettingsStore(private val prefs: AppPreferences) {

    suspend fun isWelcomeSeen(): Boolean = prefs.get(WELCOME_SEEN, false)

    suspend fun setWelcomeSeen() = prefs.set(WELCOME_SEEN, true)

    /** Backend user id, saved once `POST /v1/auth/session` succeeds. Null means not signed in. */
    suspend fun accountId(): String? = prefs.get(ACCOUNT_ID, "").ifEmpty { null }

    /** A different account than last time starts fresh: the previous account's setup is dropped. */
    suspend fun startSession(accountId: String) {
        val previous = accountId()
        if (previous != null && previous != accountId) clearAccount()
        prefs.set(ACCOUNT_ID, accountId)
    }

    suspend fun isSetupDone(): Boolean = prefs.get(SETUP_DONE, false)

    val settings: Flow<LearningSettings> = combine(
        prefs.observe(LANGUAGE_MODE, LearningSettings.Default.languageMode.name),
        prefs.observe(TELUGU_LEVEL, LearningSettings.Default.teluguLevel.name),
        prefs.observe(REMINDER_MINUTES, LearningSettings.Default.reminderTime.totalMinutes),
    ) { language, level, minutes ->
        LearningSettings(
            languageMode = LanguageMode.entries.firstOrNull { it.name == language } ?: LanguageMode.Mixed,
            teluguLevel = TeluguLevel.entries.firstOrNull { it.name == level } ?: TeluguLevel.Zero,
            reminderTime = ReminderTime.fromMinutes(minutes),
        )
    }

    /** Saves the settings and marks setup as done. */
    suspend fun completeSetup(settings: LearningSettings) {
        prefs.set(LANGUAGE_MODE, settings.languageMode.name)
        prefs.set(TELUGU_LEVEL, settings.teluguLevel.name)
        prefs.set(REMINDER_MINUTES, settings.reminderTime.totalMinutes)
        prefs.set(SETUP_DONE, true)
    }

    /** On sign-out: settings belong to the account. The Welcome screen stays seen. */
    suspend fun clearAccount() {
        prefs.remove(ACCOUNT_ID)
        prefs.remove(SETUP_DONE)
        prefs.remove(LANGUAGE_MODE)
        prefs.remove(TELUGU_LEVEL)
        prefs.remove(REMINDER_MINUTES)
    }

    private companion object {
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
        val ACCOUNT_ID = stringPreferencesKey("account_id")
        val SETUP_DONE = booleanPreferencesKey("setup_done")
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val TELUGU_LEVEL = stringPreferencesKey("telugu_level")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
    }
}
