package com.buildkt.pricetrack.domain

data class Supermarket(
    val id: String,
    val name: String,
    val logoUri: String,
    val mapsLink: String,
    val isCustom: Boolean = false,
)
