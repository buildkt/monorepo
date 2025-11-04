package com.fabrik.feature.billinginfo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fabrik.feature.address.domain.Address

@Entity(tableName = "addresses")
data class AddressDto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val street: String,
    val city: String,
    val zip: String,
    val country: String
)

internal fun Address.toDto(): AddressDto = AddressDto(
    street = street,
    city = city,
    zip = zip,
    country = country
)