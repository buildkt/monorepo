package com.buildkt.fieldservice.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JobDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String?,
    @SerialName("status") val status: String,
    @SerialName("client_id") val clientId: String,
    @SerialName("location_id") val locationId: String,
    @SerialName("technician_id") val technicianId: String?,
    @SerialName("scheduled_at") val scheduledAt: String?,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("notes") val notes: String? = null
)

@Serializable
data class JobUpdateDto(
    @SerialName("status") val status: String? = null,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("notes") val notes: String? = null
)
