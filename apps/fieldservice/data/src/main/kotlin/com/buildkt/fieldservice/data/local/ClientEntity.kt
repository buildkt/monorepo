package com.buildkt.fieldservice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey val id: String,
    val name: String,
    val contactEmail: String?,
    val phone: String?
)
