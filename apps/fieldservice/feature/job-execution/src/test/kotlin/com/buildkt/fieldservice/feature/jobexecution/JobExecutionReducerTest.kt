package com.buildkt.fieldservice.feature.jobexecution

import com.buildkt.fieldservice.domain.ChecklistItem
import com.buildkt.fieldservice.domain.ItemType
import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class JobExecutionReducerTest {

    @Test
    fun `LoadJob should set isLoading to true`() {
        val initialState = JobExecutionUiState()
        val newState = JobExecutionReducer.reduce(initialState, JobExecutionIntent.LoadJob("1"))

        assertTrue(newState.isLoading)
        assertEquals(null, newState.error)
    }

    @Test
    fun `ToggleChecklistItem should toggle isCompleted`() {
        val item = ChecklistItem("1", "Task", false, ItemType.BOOLEAN)
        val initialState = JobExecutionUiState(checklist = listOf(item))

        val newState = JobExecutionReducer.reduce(initialState, JobExecutionIntent.ToggleChecklistItem("1"))

        assertTrue(newState.checklist.first().isCompleted)
    }

    @Test
    fun `UpdateNotes should update notes in state`() {
        val initialState = JobExecutionUiState()
        val newState = JobExecutionReducer.reduce(initialState, JobExecutionIntent.UpdateNotes("New note"))

        assertEquals("New note", newState.notes)
    }

    @Test
    fun `JobLoaded result should update job and checklist`() {
        val job = Job(
            id = "1",
            title = "Title",
            description = null,
            status = JobStatus.SCHEDULED,
            clientId = "c1",
            locationId = "l1",
            technicianId = "t1",
            scheduledAt = Instant.now(),
            checklist = listOf(ChecklistItem("1", "Task", false, ItemType.BOOLEAN))
        )
        val initialState = JobExecutionUiState(isLoading = true)

        val newState = JobExecutionReducer.reduce(initialState, JobExecutionIntent.Result.JobLoaded(job))

        assertEquals(job, newState.job)
        assertEquals(job.checklist, newState.checklist)
        assertEquals(false, newState.isLoading)
    }
}
