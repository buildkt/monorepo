package com.buildkt.fieldservice.feature.jobexecution

import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.AppErrorException
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.fieldservice.domain.repository.JobRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

@MviSideEffects(uiState = JobExecutionUiState::class)
class JobExecutionSideEffectsImpl @Inject constructor(
    private val jobRepository: JobRepository
) : JobExecutionSideEffectMap() {

    override val loadJob = sideEffect<JobExecutionUiState, JobExecutionIntent> { _, intent ->
        if (intent !is JobExecutionIntent.LoadJob) return@sideEffect null
        try {
            val job = jobRepository.observeJob(intent.jobId).first()
            job?.let { JobExecutionIntent.Result.JobLoaded(it) }
                ?: JobExecutionIntent.Result.Failure(AppError.Data.Network(AppError.Data.NetworkType.NOT_FOUND))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            JobExecutionIntent.Result.Failure(AppError.Unknown(e))
        }
    }

    override val saveDraft = sideEffect<JobExecutionUiState, JobExecutionIntent> { state, _ ->
        val job = state.job ?: return@sideEffect null
        try {
            jobRepository.saveJobExecution(
                id = job.id,
                checklist = state.checklist,
                notes = state.notes,
                photos = state.photos
            )
            JobExecutionIntent.Result.SaveSuccess(isComplete = false)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            JobExecutionIntent.Result.Failure(AppError.Unknown(e))
        }
    }

    override val completeJob = sideEffect<JobExecutionUiState, JobExecutionIntent> { state, _ ->
        val job = state.job ?: return@sideEffect null
        try {
            // First save the execution data
            jobRepository.saveJobExecution(
                id = job.id,
                checklist = state.checklist,
                notes = state.notes,
                photos = state.photos
            )
            // Then update status to COMPLETED
            jobRepository.updateJobStatus(job.id, JobStatus.COMPLETED)
            JobExecutionIntent.Result.SaveSuccess(isComplete = true)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            JobExecutionIntent.Result.Failure(AppError.Unknown(e))
        }
    }
}
