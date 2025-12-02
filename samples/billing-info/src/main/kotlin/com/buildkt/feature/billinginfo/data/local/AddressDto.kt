package com.buildkt.feature.billinginfo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.feature.address.Address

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