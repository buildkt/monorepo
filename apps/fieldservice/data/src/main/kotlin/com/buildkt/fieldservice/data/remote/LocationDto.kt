package com.buildkt.fieldservice.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationDto(
    @SerialName("id") val id: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("address") val address: String,
    @SerialName("latitude") val latitude: Double?,
    @SerialName("longitude") val longitude: Double?
)
