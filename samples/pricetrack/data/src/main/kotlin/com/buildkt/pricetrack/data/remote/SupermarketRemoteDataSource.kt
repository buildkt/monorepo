package com.buildkt.pricetrack.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

interface SupermarketRemoteDataSource {
    suspend fun getSupermarkets(): List<SupermarketDto>

    suspend fun createSupermarket(
        id: String,
        name: String,
        logoUri: String,
        mapsLink: String
    ): SupermarketDto

    suspend fun updateSupermarket(
        id: String,
        name: String,
        logoUri: String,
        mapsLink: String
    ): SupermarketDto

    suspend fun deleteSupermarket(id: String)
}

class KtorSupermarketRemoteDataSource @Inject constructor(private val httpClient: HttpClient,) :
    SupermarketRemoteDataSource {

    override suspend fun getSupermarkets(): List<SupermarketDto> = httpClient.get("rest/v1/supermarkets") {
        header("Accept", "application/json")
    }.body()

    override suspend fun createSupermarket(
        id: String,
        name: String,
        logoUri: String,
        mapsLink: String
    ): SupermarketDto = httpClient.post("rest/v1/supermarkets") {
        contentType(ContentType.Application.Json)
        header("Prefer", "return=representation")
        setBody(
            buildMap {
                put("id", id)
                put("name", name)
                put("logo_uri", logoUri)
                put("maps_link", mapsLink)
            }
        )
    }.body<List<SupermarketDto>>().first()

    override suspend fun updateSupermarket(
        id: String,
        name: String,
        logoUri: String,
        mapsLink: String
    ): SupermarketDto = httpClient.patch("rest/v1/supermarkets") {
        url { parameters.append("id", "eq.$id") }
        contentType(ContentType.Application.Json)
        header("Prefer", "return=representation")
        setBody(
            buildMap {
                put("name", name)
                put("logo_uri", logoUri)
                put("maps_link", mapsLink)
            }
        )
    }.body<List<SupermarketDto>>().first()

    override suspend fun deleteSupermarket(id: String) {
        httpClient.delete("rest/v1/supermarkets") {
            url { parameters.append("id", "eq.$id") }
        }
    }
}
