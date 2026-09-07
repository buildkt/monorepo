package com.buildkt.fieldservice.data.mapper

import com.buildkt.fieldservice.data.local.ChecklistItemEntity
import com.buildkt.fieldservice.data.local.JobEntity
import com.buildkt.fieldservice.data.local.PhotoEntity
import com.buildkt.fieldservice.data.remote.ChecklistItemDto
import com.buildkt.fieldservice.data.remote.JobDto
import com.buildkt.fieldservice.data.remote.PhotoDto
import com.buildkt.fieldservice.domain.ChecklistItem
import com.buildkt.fieldservice.domain.ItemType
import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.fieldservice.domain.Photo
import java.time.Instant

fun JobDto.toEntity(): JobEntity = JobEntity(
    id = id,
    title = title,
    description = description,
    status = status,
    clientId = clientId,
    locationId = locationId,
    technicianId = technicianId,
    scheduledAt = scheduledAt,
    startedAt = startedAt,
    completedAt = completedAt,
    notes = notes,
    isPendingSync = false
)

fun JobEntity.toDomain(
    checklist: List<ChecklistItem> = emptyList(),
    photos: List<Photo> = emptyList()
): Job = Job(
    id = id,
    title = title,
    description = description,
    status = JobStatus.valueOf(status.uppercase()),
    clientId = clientId,
    locationId = locationId,
    technicianId = technicianId,
    scheduledAt = scheduledAt?.let { Instant.parse(it) },
    startedAt = startedAt?.let { Instant.parse(it) },
    completedAt = completedAt?.let { Instant.parse(it) },
    checklist = checklist,
    photos = photos,
    notes = notes
)

fun Job.toEntity(isPendingSync: Boolean = false): JobEntity = JobEntity(
    id = id,
    title = title,
    description = description,
    status = status.name.lowercase(),
    clientId = clientId,
    locationId = locationId,
    technicianId = technicianId,
    scheduledAt = scheduledAt?.toString(),
    startedAt = startedAt?.toString(),
    completedAt = completedAt?.toString(),
    notes = notes,
    isPendingSync = isPendingSync
)

fun ChecklistItemDto.toEntity(): ChecklistItemEntity = ChecklistItemEntity(
    id = id,
    jobId = jobId,
    description = description,
    isCompleted = isCompleted,
    resultType = resultType,
    textValue = textValue,
    photoUrl = photoUrl,
    isPendingSync = false
)

fun ChecklistItemEntity.toDomain(): ChecklistItem = ChecklistItem(
    id = id,
    description = description,
    isCompleted = isCompleted,
    resultType = ItemType.valueOf(resultType.uppercase()),
    textValue = textValue,
    photoUrl = photoUrl
)

fun ChecklistItem.toEntity(jobId: String, isPendingSync: Boolean = false): ChecklistItemEntity = ChecklistItemEntity(
    id = id,
    jobId = jobId,
    description = description,
    isCompleted = isCompleted,
    resultType = resultType.name.lowercase(),
    textValue = textValue,
    photoUrl = photoUrl,
    isPendingSync = isPendingSync
)

fun PhotoDto.toEntity(): PhotoEntity = PhotoEntity(
    id = id,
    jobId = jobId,
    localUri = "", // Remote doesn't have local URI
    remoteUrl = remoteUrl,
    thumbnailUrl = thumbnailUrl,
    isFullResUploaded = isFullResUploaded,
    isPendingSync = false
)

fun PhotoEntity.toDomain(): Photo = Photo(
    id = id,
    localUri = localUri,
    remoteUrl = remoteUrl,
    thumbnailRemoteUrl = thumbnailUrl,
    isFullResUploaded = isFullResUploaded
)

fun Photo.toEntity(jobId: String, isPendingSync: Boolean = false): PhotoEntity = PhotoEntity(
    id = id,
    jobId = jobId,
    localUri = localUri,
    remoteUrl = remoteUrl,
    thumbnailUrl = thumbnailRemoteUrl,
    isFullResUploaded = isFullResUploaded,
    isPendingSync = isPendingSync
)
