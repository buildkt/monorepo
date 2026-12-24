package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Sync
import com.buildkt.pricetrack.api.SyncChangesDto
import com.buildkt.pricetrack.api.SyncOperationDto
import com.buildkt.pricetrack.api.SyncPushDto
import com.buildkt.pricetrack.api.SyncResultDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import javax.inject.Inject

interface SyncRemoteDataSource {

    /** Sends at most [Sync.MAX_OPERATIONS] edits; the results are in the order of [operations]. Safe to retry. */
    suspend fun push(operations: List<SyncOperationDto>): List<SyncResultDto>

    /**
     * The next page of what changed after [cursor] (`null`: everything there is).
     *
     * @throws SyncCursorExpiredException if [cursor] is too old, so the device has to start over.
     */
    suspend fun changes(cursor: String?): SyncChangesDto
}

class SyncCursorExpiredException : Exception("The sync cursor is too old")

class KtorSyncRemoteDataSource @Inject constructor(private val httpClient: HttpClient) : SyncRemoteDataSource {

    override suspend fun push(operations: List<SyncOperationDto>): List<SyncResultDto> =
        httpClient.post(Sync.PUSH) { setBody(SyncPushDto(operations)) }.body()

    override suspend fun changes(cursor: String?): SyncChangesDto = try {
        httpClient.get(Sync.CHANGES) {
            if (cursor != null) parameter(Sync.SINCE, cursor)
        }.body()
    } catch (e: ClientRequestException) {
        throw if (e.response.status == HttpStatusCode.Gone) SyncCursorExpiredException() else e
    }
}
