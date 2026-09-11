package com.buildkt.fieldservice.feature.jobexecution

import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.Job

sealed interface JobExecutionIntent {
    data class LoadJob(val jobId: String) : JobExecutionIntent
    data class ToggleChecklistItem(val itemId: String) : JobExecutionIntent
    data class UpdateNotes(val notes: String) : JobExecutionIntent
    data class AddPhoto(val localUri: String) : JobExecutionIntent
    data object SaveDraft : JobExecutionIntent
    data object CompleteJob : JobExecutionIntent

    sealed interface Result : JobExecutionIntent {
        data class JobLoaded(val job: Job) : Result
        data class SaveSuccess(val isComplete: Boolean) : Result
        data class Failure(val error: AppError) : Result
    }
}
