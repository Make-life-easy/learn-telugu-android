package com.learntelugu.features.auth

import com.learntelugu.core.account.UserDto
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import kotlinx.serialization.Serializable

@Serializable
internal data class SessionDto(val user: UserDto, val isNewUser: Boolean)

/** `POST /v1/auth/session` creates the account on first login and returns the user. */
internal fun interface SessionApi {
    suspend fun createSession(): AppResult<SessionDto>
}

internal class KtorSessionApi(private val client: HttpClient) : SessionApi {
    override suspend fun createSession(): AppResult<SessionDto> = safeApiCall { client.post("v1/auth/session").body() }
}
