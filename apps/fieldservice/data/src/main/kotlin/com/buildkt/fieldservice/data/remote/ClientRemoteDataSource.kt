package com.buildkt.fieldservice.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

interface ClientRemoteDataSource {
    suspend fun getClients(): List<ClientDto>
    suspend fun getLocations(clientId: String): List<LocationDto>
}

class KtorClientRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient
) : ClientRemoteDataSource {

    override suspend fun getClients(): List<ClientDto> = httpClient
        .get("rest/v1/clients")
        .body()

    override suspend fun getLocations(clientId: String): List<LocationDto> = httpClient
        .get("rest/v1/locations") {
            url { parameters.append("client_id", "eq.$clientId") }
        }
        .body()
}
