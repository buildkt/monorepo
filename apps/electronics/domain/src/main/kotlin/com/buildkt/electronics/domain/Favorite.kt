package com.buildkt.electronics.domain

data class Favorite(
    val productId: String,
    val userId: String,
    val addedAtMillis: Long,
)
