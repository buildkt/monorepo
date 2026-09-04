package com.buildkt.fieldservice.domain

data class Location(
    val id: String,
    val clientId: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?
)
