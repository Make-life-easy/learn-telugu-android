package com.learntelugu.features.auth

import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import com.learntelugu.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import kotlinx.serialization.Serializable

@Serializable
internal data class SessionDto(val user: UserDto, val isNewUser: Boolean)

@Serializable
internal data class UserDto(
    val id: String,
    val languageMode: String = "mixed",
    val teluguLevel: String = "zero",
    val reminderTime: String = "20:00",
)

internal fun UserDto.toSettings(): LearningSettings {
    val default = LearningSettings.Default
    return LearningSettings(
        languageMode = LanguageMode.entries.firstOrNull { it.name.equals(languageMode, ignoreCase = true) }
            ?: default.languageMode,
        teluguLevel = TeluguLevel.entries.firstOrNull { it.name.equals(teluguLevel, ignoreCase = true) }
            ?: default.teluguLevel,
        reminderTime = ReminderTime.parse(reminderTime) ?: default.reminderTime,
    )
}

/** `POST /v1/auth/session` creates the account on first login and returns the user. */
internal fun interface SessionApi {
    suspend fun createSession(): AppResult<SessionDto>
}

internal class KtorSessionApi(private val client: HttpClient) : SessionApi {
    override suspend fun createSession(): AppResult<SessionDto> = safeApiCall { client.post("v1/auth/session").body() }
}
