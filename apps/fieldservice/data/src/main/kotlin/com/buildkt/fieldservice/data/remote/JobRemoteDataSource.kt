package com.buildkt.fieldservice.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

interface JobRemoteDataSource {
    suspend fun getJobs(): List<JobDto>
    suspend fun getJob(id: String): JobDto?
    suspend fun updateJob(id: String, update: JobUpdateDto): JobDto
    suspend fun getChecklist(jobId: String): List<ChecklistItemDto>
    suspend fun updateChecklistItem(id: String, isCompleted: Boolean, textValue: String?, photoUrl: String?): ChecklistItemDto
    suspend fun getPhotos(jobId: String): List<PhotoDto>
    suspend fun uploadPhoto(jobId: String, fileName: String, bytes: ByteArray, contentType: ContentType): String
}

class KtorJobRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : JobRemoteDataSource {

    override suspend fun getJobs(): List<JobDto> = httpClient
        .get("rest/v1/jobs") {
            header("Prefer", "count=exact")
        }
        .body()

    override suspend fun getJob(id: String): JobDto? {
        val results: List<JobDto> = httpClient.get("rest/v1/jobs") {
            url { parameters.append("id", "eq.$id") }
        }.body()
        return results.firstOrNull()
    }

    override suspend fun updateJob(id: String, update: JobUpdateDto): JobDto = httpClient
        .patch("rest/v1/jobs") {
            url { parameters.append("id", "eq.$id") }
            contentType(ContentType.Application.Json)
            header("Prefer", "return=representation")
            setBody(update)
        }
        .body<List<JobDto>>()
        .first()

    override suspend fun getChecklist(jobId: String): List<ChecklistItemDto> = httpClient
        .get("rest/v1/checklist_items") {
            url { parameters.append("job_id", "eq.$jobId") }
        }
        .body()

    override suspend fun updateChecklistItem(
        id: String,
        isCompleted: Boolean,
        textValue: String?,
        photoUrl: String?
    ): ChecklistItemDto = httpClient
        .patch("rest/v1/checklist_items") {
            url { parameters.append("id", "eq.$id") }
            contentType(ContentType.Application.Json)
            header("Prefer", "return=representation")
            setBody(
                mapOf(
                    "is_completed" to isCompleted,
                    "text_value" to textValue,
                    "photo_url" to photoUrl
                )
            )
        }
        .body<List<ChecklistItemDto>>()
        .first()

    override suspend fun getPhotos(jobId: String): List<PhotoDto> = httpClient
        .get("rest/v1/job_photos") {
            url { parameters.append("job_id", "eq.$jobId") }
        }
        .body()

    override suspend fun uploadPhoto(
        jobId: String,
        fileName: String,
        bytes: ByteArray,
        contentType: ContentType
    ): String {
        val path = "$jobId/$fileName"
        httpClient.put("storage/v1/object/job-photos/$path") {
            header("x-upsert", "true")
            contentType(contentType)
            setBody(bytes)
        }
        return path
    }
}
