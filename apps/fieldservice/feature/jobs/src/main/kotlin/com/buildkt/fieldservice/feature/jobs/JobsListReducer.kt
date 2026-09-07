package com.buildkt.fieldservice.feature.jobs

import com.buildkt.mvi.Reducer
import kotlinx.coroutines.flow.map

val JobsListReducer: Reducer<JobsListUiState, JobsListIntent> = Reducer { state, intent ->
    when (intent) {
        is JobsListIntent.LoadJobs,
        is JobsListIntent.Refresh -> state.copy(
            isLoading = true,
            error = null
        )

        is JobsListIntent.LoadJobsResult.Success -> state.copy(
            isLoading = false,
            jobs = intent.jobs.map { jobs ->
                jobs.map { job -> JobUiState(job) }
            },
            error = null
        )

        is JobsListIntent.LoadJobsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error
        )

        is JobsListIntent.LoadProfileResult.Success -> state.copy(
            userRole = intent.role
        )

        is JobsListIntent.UpdateSearch -> state.copy(
            searchQuery = intent.query
        )

        is JobsListIntent.FilterStatus -> state.copy(
            filterStatus = intent.status
        )

        is JobsListIntent.JobSelected,
        is JobsListIntent.LoadProfileResult.Failure -> state
    }
}
