package com.buildkt.fieldservice.domain.repository

import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.fieldservice.domain.Photo
import com.buildkt.fieldservice.domain.ChecklistItem
import kotlinx.coroutines.flow.Flow

interface JobRepository {
    fun observeJobs(): Flow<List<Job>>
    fun observeJob(id: String): Flow<Job?>
    suspend fun refreshJobs(): Result<Unit>
    suspend fun updateJobStatus(id: String, status: JobStatus): Result<Unit>
    suspend fun saveJobExecution(
        id: String,
        checklist: List<ChecklistItem>,
        notes: String?,
        photos: List<Photo>
    ): Result<Unit>
    suspend fun syncPendingJobs(): Result<Unit>
}
