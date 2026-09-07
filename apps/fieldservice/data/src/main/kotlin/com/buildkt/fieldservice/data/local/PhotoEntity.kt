package com.buildkt.fieldservice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_photos")
data class PhotoEntity(
    @PrimaryKey val id: String,
    val jobId: String,
    val localUri: String,
    val remoteUrl: String?,
    val thumbnailUrl: String?,
    val isFullResUploaded: Boolean,
    val isPendingSync: Boolean = false
)
