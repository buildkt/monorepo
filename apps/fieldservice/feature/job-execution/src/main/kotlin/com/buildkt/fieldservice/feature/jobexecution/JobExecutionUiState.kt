package com.buildkt.fieldservice.feature.jobexecution

import androidx.compose.runtime.Immutable
import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.ChecklistItem
import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.Photo

@Immutable
data class JobExecutionUiState(
    val isLoading: Boolean = false,
    val job: Job? = null,
    val isSaving: Boolean = false,
    val error: AppError? = null,
    val checklist: List<ChecklistItem> = emptyList(),
    val notes: String = "",
    val photos: List<Photo> = emptyList()
) {
    val canComplete: Boolean
        get() = checklist.isNotEmpty() && checklist.all { it.isCompleted } && !isSaving

    val hasChanges: Boolean
        get() = job?.let {
            it.checklist != checklist || it.notes != notes || it.photos != photos
        } ?: false
}
