package com.buildkt.fieldservice.feature.jobs

import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import kotlinx.coroutines.flow.flowOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class JobsListReducerTest {

    @Test
    fun `LoadJobs should set isLoading to true`() {
        val initialState = JobsListUiState()
        val newState = JobsListReducer.reduce(initialState, JobsListIntent.LoadJobs)

        assertTrue(newState.isLoading)
        assertEquals(null, newState.error)
    }

    @Test
    fun `JobsLoaded result should update state and set isLoading to false`() {
        val initialState = JobsListUiState(isLoading = true)
        val jobs = listOf(
            Job(
                id = "1",
                title = "Job 1",
                description = "Desc 1",
                status = JobStatus.SCHEDULED,
                clientId = "c1",
                locationId = "l1",
                technicianId = "t1",
                scheduledAt = Instant.now()
            )
        )

        val newState = JobsListReducer.reduce(
            initialState,
            JobsListIntent.LoadJobsResult.Success(flowOf(jobs))
        )

        assertFalse(newState.isLoading)
        assertEquals(null, newState.error)
    }

    @Test
    fun `UpdateSearch should update searchQuery`() {
        val initialState = JobsListUiState()
        val newState = JobsListReducer.reduce(initialState, JobsListIntent.UpdateSearch("test"))

        assertEquals("test", newState.searchQuery)
    }
}
