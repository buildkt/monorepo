package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.data.local.SupermarketEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SupermarketDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("logo_uri") val logoUri: String,
    @SerialName("maps_link") val mapsLink: String,
    @SerialName("user_id") val userId: String? = null,
) {
    fun toEntity(): SupermarketEntity = SupermarketEntity(
        id = id,
        name = name,
        logoUri = logoUri,
        mapsLink = mapsLink,
        userId = userId,
    )
}

@Serializable
data class SupermarketUpdateDto(
    @SerialName("name") val name: String,
    @SerialName("logo_uri") val logoUri: String,
    @SerialName("maps_link") val mapsLink: String,
)
