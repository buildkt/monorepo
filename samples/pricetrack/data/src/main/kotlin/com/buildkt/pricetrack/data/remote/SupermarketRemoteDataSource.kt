package com.buildkt.pricetrack.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import javax.inject.Inject

interface SupermarketRemoteDataSource {
    suspend fun getSupermarkets(): List<SupermarketDto>
}

class KtorSupermarketRemoteDataSource @Inject constructor(private val httpClient: HttpClient,) :
    SupermarketRemoteDataSource {

    override suspend fun getSupermarkets(): List<SupermarketDto> = httpClient.get("rest/v1/supermarkets") {
        header("Accept", "application/json")
    }.body()
}
