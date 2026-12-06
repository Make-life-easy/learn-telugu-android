package com.learntelugu.core.progress

import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.network.safeApiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.Serializable

@Serializable
data class ProgressDto(
    val currentDay: Int = 1,
    val level: Int = 1,
    val today: String,
    val streak: StreakDto = StreakDto(),
    val wordsLearned: Int = 0,
    val averageScore: Int? = null,
    val month: String,
    val completedDays: List<String> = emptyList(),
    val wordsToRevise: List<RevisionWordDto> = emptyList(),
)

@Serializable
data class StreakDto(val current: Int = 0, val longest: Int = 0, val completedToday: Boolean = false)

@Serializable
data class RevisionWordDto(
    val wordId: Long,
    val telugu: String,
    val romanised: String = "",
    val meaning: String = "",
    val mistakes: Int = 0,
)

/** `GET /v1/progress`. An interface so tests can use a fake backend. */
fun interface ProgressApi {
    /** [month] is "YYYY-MM"; null means the learner's current month. */
    suspend fun get(month: String?): AppResult<ProgressDto>
}

internal class KtorProgressApi(private val client: HttpClient) : ProgressApi {
    override suspend fun get(month: String?): AppResult<ProgressDto> = safeApiCall {
        client.get("v1/progress") { month?.let { parameter("month", it) } }.body()
    }
}
