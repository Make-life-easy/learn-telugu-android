package com.learntelugu.core.account

import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.common.result.map
import com.learntelugu.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody

/** The account endpoints. An interface so tests can use a fake backend. */
interface AccountApi {
    /** `GET /v1/me`. */
    suspend fun me(): AppResult<UserDto>

    /** `PUT /v1/settings`. Returns the updated user. */
    suspend fun saveSettings(body: SettingsDto): AppResult<UserDto>
}

internal class KtorAccountApi(private val client: HttpClient) : AccountApi {
    override suspend fun me(): AppResult<UserDto> =
        safeApiCall { client.get("v1/me").body<UserEnvelope>() }.map { it.user }

    override suspend fun saveSettings(body: SettingsDto): AppResult<UserDto> =
        safeApiCall { client.put("v1/settings") { setBody(body) }.body<UserEnvelope>() }.map { it.user }
}
