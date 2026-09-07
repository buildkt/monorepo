package com.buildkt.fieldservice.data

import com.buildkt.coroutines.IoDispatcher
import com.buildkt.fieldservice.data.local.JobDao
import com.buildkt.fieldservice.data.mapper.runDataCatching
import com.buildkt.fieldservice.data.mapper.toDomain
import com.buildkt.fieldservice.data.mapper.toEntity
import com.buildkt.fieldservice.data.remote.JobRemoteDataSource
import com.buildkt.fieldservice.data.remote.JobUpdateDto
import com.buildkt.fieldservice.domain.ChecklistItem
import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.fieldservice.domain.Photo
import com.buildkt.fieldservice.domain.repository.JobRepository
import io.ktor.http.ContentType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class JobRepositoryImpl @Inject constructor(
    private val jobDao: JobDao,
    private val remoteDataSource: JobRemoteDataSource,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : JobRepository {

    override fun observeJobs(): Flow<List<Job>> = jobDao.observeJobs().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun observeJob(id: String): Flow<Job?> = combine(
        jobDao.observeJob(id),
        jobDao.observeChecklist(id),
        jobDao.observePhotos(id)
    ) { jobEntity, checklistEntities, photoEntities ->
        jobEntity?.toDomain(
            checklist = checklistEntities.map { it.toDomain() },
            photos = photoEntities.map { it.toDomain() }
        )
    }

    override suspend fun refreshJobs(): Result<Unit> = withContext(ioDispatcher) {
        kotlin.runCatching {
            val remoteJobs = remoteDataSource.getJobs()
            jobDao.insertJobs(remoteJobs.map { it.toEntity() })
        }
    }

    override suspend fun updateJobStatus(id: String, status: JobStatus): Result<Unit> = withContext(ioDispatcher) {
        runDataCatching {
            // Optimistic update
            val currentJob = jobDao.getJob(id) ?: throw Exception("Job not found")
            jobDao.insertJob(currentJob.copy(status = status.name.lowercase(), isPendingSync = true))

            try {
                val updatedDto = remoteDataSource.updateJob(id, JobUpdateDto(status = status.name.lowercase()))
                jobDao.insertJob(updatedDto.toEntity())
            } catch (e: Exception) {
                // If remote fails, it stays pending sync
            }
        }.run { Result.success(Unit) }
    }

    override suspend fun saveJobExecution(
        id: String,
        checklist: List<ChecklistItem>,
        notes: String?,
        photos: List<Photo>
    ): Result<Unit> = withContext(ioDispatcher) {
        runDataCatching {
            // Local update first
            jobDao.insertChecklist(checklist.map { it.toEntity(id, isPendingSync = true) })
            val currentJob = jobDao.getJob(id) ?: throw Exception("Job not found")
            jobDao.insertJob(currentJob.copy(notes = notes, isPendingSync = true))
            jobDao.insertPhotos(photos.map { it.toEntity(id, isPendingSync = true) })

            // Try to sync checklist items one by one or as needed
            checklist.forEach { item ->
                try {
                    remoteDataSource.updateChecklistItem(
                        id = item.id,
                        isCompleted = item.isCompleted,
                        textValue = item.textValue,
                        photoUrl = item.photoUrl
                    )
                    jobDao.insertChecklist(listOf(item.toEntity(id, isPendingSync = false)))
                } catch (e: Exception) {
                    // Stay pending
                }
            }
        }.run { Result.success(Unit) }
    }

    override suspend fun syncPendingJobs(): Result<Unit> = withContext(ioDispatcher) {
        // Implementation for background sync
        Result.success(Unit)
    }
}
