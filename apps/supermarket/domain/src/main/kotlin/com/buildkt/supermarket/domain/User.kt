package com.buildkt.supermarket.domain

data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val defaultAddressId: String?,
    val defaultPaymentMethodId: String?,
)
