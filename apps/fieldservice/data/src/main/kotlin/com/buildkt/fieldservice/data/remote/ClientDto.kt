package com.buildkt.fieldservice.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClientDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("contact_email") val contactEmail: String?,
    @SerialName("phone") val phone: String?
)
