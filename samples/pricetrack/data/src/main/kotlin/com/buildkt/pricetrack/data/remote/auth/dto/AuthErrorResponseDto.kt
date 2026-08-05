package com.buildkt.pricetrack.data.remote.auth.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthErrorResponseDto(
    @SerialName("code") val code: Int,
    @SerialName("error_code") val errorCode: String? = null,
    @SerialName("msg") val msg: String
)
