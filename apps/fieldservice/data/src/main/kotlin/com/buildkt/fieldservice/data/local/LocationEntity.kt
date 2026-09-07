package com.buildkt.fieldservice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: String,
    val clientId: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?
)
