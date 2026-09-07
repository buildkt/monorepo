package com.buildkt.fieldservice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val clientId: String,
    val locationId: String,
    val technicianId: String?,
    val scheduledAt: String?,
    val startedAt: String? = null,
    val completedAt: String? = null,
    val notes: String? = null,
    val isPendingSync: Boolean = false
)
