package com.buildkt.fieldservice.domain

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String? = null,
    val expiresAt: Long? = null,
) {
    fun isExpired(): Boolean = expiresAt?.let { it <= currentTimeSeconds() } ?: false

    private fun currentTimeSeconds(): Long = System.currentTimeMillis() / 1000
}
