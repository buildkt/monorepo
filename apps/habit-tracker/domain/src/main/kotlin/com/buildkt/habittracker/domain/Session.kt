package com.buildkt.habittracker.domain

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String? = null,
    val expiresAt: Long? = null,
)
