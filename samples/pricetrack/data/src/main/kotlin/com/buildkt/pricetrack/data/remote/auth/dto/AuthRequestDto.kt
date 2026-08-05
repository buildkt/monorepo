package com.buildkt.pricetrack.data.remote.auth.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthRequestDto(
    @SerialName(value = "email") val email: String,
    @SerialName(value = "password") val password: String
)
