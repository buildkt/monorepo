package com.buildkt.fieldservice.domain

import java.time.Instant

data class Job(
    val id: String,
    val title: String,
    val description: String?,
    val status: JobStatus,
    val clientId: String,
    val locationId: String,
    val technicianId: String?,
    val scheduledAt: Instant?,
    val startedAt: Instant? = null,
    val completedAt: Instant? = null,
    val checklist: List<ChecklistItem> = emptyList(),
    val photos: List<Photo> = emptyList(),
    val notes: String? = null
)

enum class JobStatus {
    SCHEDULED,
    IN_PROGRESS,
    DRAFT,
    COMPLETED,
    CANCELLED
}

data class Photo(
    val id: String,
    val localUri: String,
    val remoteUrl: String? = null,
    val thumbnailRemoteUrl: String? = null,
    val isFullResUploaded: Boolean = false
)
