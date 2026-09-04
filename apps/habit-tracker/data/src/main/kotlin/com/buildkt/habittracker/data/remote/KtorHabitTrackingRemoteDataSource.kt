package com.buildkt.habittracker.data.remote

import com.buildkt.habittracker.data.remote.dto.HabitEntryDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

class KtorHabitTrackingRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : HabitTrackingRemoteDataSource {

    override suspend fun getEntries(habitId: String?): List<HabitEntryDto> =
        httpClient.get("rest/v1/entries") {
            url {
                if (habitId != null) parameters.append("habit_id", "eq.$habitId")
            }
        }.body()

    override suspend fun addEntry(entry: HabitEntryDto) {
        httpClient.post("rest/v1/entries") {
            contentType(ContentType.Application.Json)
            setBody(entry)
        }
    }
}
