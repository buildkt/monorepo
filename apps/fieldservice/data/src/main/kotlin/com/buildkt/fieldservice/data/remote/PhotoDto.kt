package com.buildkt.fieldservice.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhotoDto(
    @SerialName("id") val id: String,
    @SerialName("job_id") val jobId: String,
    @SerialName("remote_url") val remoteUrl: String?,
    @SerialName("thumbnail_url") val thumbnailUrl: String?,
    @SerialName("is_full_res_uploaded") val isFullResUploaded: Boolean
)
