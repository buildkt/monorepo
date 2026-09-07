package com.buildkt.fieldservice.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChecklistItemDto(
    @SerialName("id") val id: String,
    @SerialName("job_id") val jobId: String,
    @SerialName("description") val description: String,
    @SerialName("is_completed") val isCompleted: Boolean,
    @SerialName("result_type") val resultType: String,
    @SerialName("text_value") val textValue: String?,
    @SerialName("photo_url") val photoUrl: String?
)
