package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Supermarkets
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import javax.inject.Inject

interface SupermarketRemoteDataSource {
    /** The shared supermarkets and the signed-in user's own. */
    suspend fun getSupermarkets(): List<SupermarketDto>

    /** Creates the supermarket [id] or replaces it; safe to retry. */
    suspend fun upsertSupermarket(id: String, name: String, logoUri: String, mapsLink: String): SupermarketDto

    /** Deletes the supermarket; deleting one that's already gone succeeds. */
    suspend fun deleteSupermarket(id: String)
}

class KtorSupermarketRemoteDataSource @Inject constructor(private val httpClient: HttpClient) :
    SupermarketRemoteDataSource {

    override suspend fun getSupermarkets(): List<SupermarketDto> = httpClient.get(Supermarkets.ALL).body()

    override suspend fun upsertSupermarket(
        id: String,
        name: String,
        logoUri: String,
        mapsLink: String
    ): SupermarketDto = httpClient.put(Supermarkets.byId(id)) {
        setBody(SupermarketUpsertDto(name, logoUri, mapsLink))
    }.body()

    override suspend fun deleteSupermarket(id: String) {
        httpClient.delete(Supermarkets.byId(id))
    }
}
