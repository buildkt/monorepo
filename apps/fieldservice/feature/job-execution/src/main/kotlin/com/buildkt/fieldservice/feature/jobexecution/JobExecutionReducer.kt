package com.buildkt.fieldservice.feature.jobexecution

import com.buildkt.mvi.Reducer

val JobExecutionReducer = Reducer<JobExecutionUiState, JobExecutionIntent> { state, intent ->
    when (intent) {
        is JobExecutionIntent.LoadJob -> state.copy(isLoading = true, error = null)
        is JobExecutionIntent.UpdateNotes -> state.copy(notes = intent.notes)
        is JobExecutionIntent.ToggleChecklistItem -> {
            val updatedChecklist = state.checklist.map {
                if (it.id == intent.itemId) it.copy(isCompleted = !it.isCompleted) else it
            }
            state.copy(checklist = updatedChecklist)
        }
        is JobExecutionIntent.SaveDraft,
        is JobExecutionIntent.CompleteJob -> state.copy(isSaving = true, error = null)

        is JobExecutionIntent.Result.JobLoaded -> state.copy(
            isLoading = false,
            job = intent.job,
            checklist = intent.job.checklist,
            notes = intent.job.notes ?: "",
            photos = intent.job.photos
        )
        is JobExecutionIntent.Result.SaveSuccess -> state.copy(isSaving = false)
        is JobExecutionIntent.Result.Failure -> state.copy(
            isLoading = false,
            isSaving = false,
            error = intent.error
        )
        else -> state
    }
}
