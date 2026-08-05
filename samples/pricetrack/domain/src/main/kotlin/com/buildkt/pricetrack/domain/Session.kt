package com.buildkt.pricetrack.domain

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String
)
