package com.buildkt.supermarket.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.Address

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val streetAddress: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String,
    val isDefault: Boolean,
) {
    fun toDomain(): Address = Address(
        id = id,
        fullName = fullName,
        phone = phone,
        streetAddress = streetAddress,
        city = city,
        state = state,
        postalCode = postalCode,
        country = country,
        isDefault = isDefault,
    )
}

fun Address.toEntity(): AddressEntity = AddressEntity(
    id = id,
    fullName = fullName,
    phone = phone,
    streetAddress = streetAddress,
    city = city,
    state = state,
    postalCode = postalCode,
    country = country,
    isDefault = isDefault,
)
