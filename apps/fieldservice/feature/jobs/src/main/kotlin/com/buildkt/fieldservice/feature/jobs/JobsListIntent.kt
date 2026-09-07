package com.buildkt.fieldservice.feature.jobs

import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.fieldservice.domain.UserRole
import kotlinx.coroutines.flow.Flow

sealed interface JobsListIntent {

    data object LoadJobs : JobsListIntent

    data object Refresh : JobsListIntent

    data class JobSelected(val jobId: String) : JobsListIntent

    data class UpdateSearch(val query: String) : JobsListIntent

    data class FilterStatus(val status: JobStatus?) : JobsListIntent

    sealed interface LoadJobsResult : JobsListIntent {

        data class Success(val jobs: Flow<List<Job>>) : LoadJobsResult

        data class Failure(val error: AppError) : LoadJobsResult
    }

    sealed interface LoadProfileResult : JobsListIntent {

        data class Success(val role: UserRole) : LoadProfileResult

        data class Failure(val error: AppError) : LoadProfileResult
    }
}
