package com.buildkt.fieldservice.feature.jobs

import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.AppErrorException
import com.buildkt.fieldservice.domain.repository.JobRepository
import com.buildkt.fieldservice.domain.repository.UserRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

@MviSideEffects(uiState = JobsListUiState::class)
class JobsListSideEffectsImpl @Inject constructor(
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository
) : JobsListSideEffectMap() {

    override val loadJobs = sideEffect<JobsListUiState, JobsListIntent> { _, _ ->
        try {
            // Trigger profile load as well (or handle separately)
            val profile = userRepository.observeCurrentProfile().firstOrNull()
            profile?.let { JobsListIntent.LoadProfileResult.Success(it.role) }

            val jobsFlow = jobRepository.observeJobs()
            JobsListIntent.LoadJobsResult.Success(jobs = jobsFlow)
        } catch (e: AppErrorException) {
            JobsListIntent.LoadJobsResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            JobsListIntent.LoadJobsResult.Failure(error = AppError.Unknown(e))
        }
    }

    override val refresh = sideEffect<JobsListUiState, JobsListIntent> { _, _ ->
        try {
            jobRepository.refreshJobs()
            val jobsFlow = jobRepository.observeJobs()
            JobsListIntent.LoadJobsResult.Success(jobs = jobsFlow)
        } catch (e: AppErrorException) {
            JobsListIntent.LoadJobsResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            JobsListIntent.LoadJobsResult.Failure(error = AppError.Unknown(e))
        }
    }
}
