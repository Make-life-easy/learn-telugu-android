package com.learntelugu.core.account

import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import kotlinx.serialization.Serializable

/** The backend's user, as returned by `/v1/auth/session`, `/v1/me` and `PUT /v1/settings`. */
@Serializable
data class UserDto(
    val id: String,
    val email: String = "",
    val displayName: String = "",
    val languageMode: String = "mixed",
    val teluguLevel: String = "zero",
    val reminderTime: String = "20:00",
    val remindersEnabled: Boolean = true,
    /** True once the app has saved settings at least once (the Setup screen). */
    val setupCompleted: Boolean = false,
)

fun UserDto.toSettings(): LearningSettings {
    val default = LearningSettings.Default
    return LearningSettings(
        languageMode = LanguageMode.entries.firstOrNull { it.name.equals(languageMode, ignoreCase = true) }
            ?: default.languageMode,
        teluguLevel = TeluguLevel.entries.firstOrNull { it.name.equals(teluguLevel, ignoreCase = true) }
            ?: default.teluguLevel,
        reminderTime = ReminderTime.parse(reminderTime) ?: default.reminderTime,
        remindersEnabled = remindersEnabled,
    )
}

/** Body of `PUT /v1/settings`. Every field is required. */
@Serializable
data class SettingsDto(
    val languageMode: String,
    val teluguLevel: String,
    val reminderTime: String,
    val timeZone: String,
    val remindersEnabled: Boolean,
)

fun LearningSettings.toDto(timeZone: String) = SettingsDto(
    languageMode = languageMode.name.lowercase(),
    teluguLevel = teluguLevel.name.lowercase(),
    reminderTime = "${reminderTime.hour.toString().padStart(2, '0')}:${reminderTime.minute.toString().padStart(2, '0')}",
    timeZone = timeZone,
    remindersEnabled = remindersEnabled,
)

@Serializable
internal data class UserEnvelope(val user: UserDto)
