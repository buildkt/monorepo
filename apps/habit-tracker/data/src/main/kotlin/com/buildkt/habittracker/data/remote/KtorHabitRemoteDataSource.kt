package com.buildkt.habittracker.data.remote

import com.buildkt.habittracker.data.remote.dto.HabitDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

class KtorHabitRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : HabitRemoteDataSource {

    override suspend fun getHabits(): List<HabitDto> =
        httpClient.get("rest/v1/habits?select=*").body()

    override suspend fun upsertHabit(habit: HabitDto) {
        httpClient.post("rest/v1/habits") {
            contentType(ContentType.Application.Json)
            header("Prefer", "resolution=merge-duplicates")
            setBody(habit)
        }
    }

    override suspend fun deleteHabit(id: String) {
        httpClient.delete("rest/v1/habits") {
            url { parameters.append("id", "eq.$id") }
        }
    }
}
