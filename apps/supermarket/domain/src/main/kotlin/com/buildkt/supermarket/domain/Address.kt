package com.buildkt.supermarket.domain

data class Address(
    val id: String,
    val fullName: String,
    val phone: String,
    val streetAddress: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
    val isDefault: Boolean,
) {
    val formattedAddress: String
        get() = "$streetAddress, $city, $state $postalCode, $country"
}
