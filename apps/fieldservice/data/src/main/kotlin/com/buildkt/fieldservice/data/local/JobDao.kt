package com.buildkt.fieldservice.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY scheduledAt ASC")
    fun observeJobs(): Flow<List<JobEntity>>

    @Query("SELECT * FROM jobs WHERE id = :id")
    fun observeJob(id: String): Flow<JobEntity?>

    @Query("SELECT * FROM jobs WHERE id = :id")
    suspend fun getJob(id: String): JobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobEntity)

    @Query("SELECT * FROM checklist_items WHERE jobId = :jobId")
    fun observeChecklist(jobId: String): Flow<List<ChecklistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklist(items: List<ChecklistItemEntity>)

    @Query("SELECT * FROM job_photos WHERE jobId = :jobId")
    fun observePhotos(jobId: String): Flow<List<PhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<PhotoEntity>)

    @Query("SELECT * FROM jobs WHERE isPendingSync = 1")
    suspend fun getPendingJobs(): List<JobEntity>

    @Query("SELECT * FROM checklist_items WHERE isPendingSync = 1")
    suspend fun getPendingChecklistItems(): List<ChecklistItemEntity>

    @Query("SELECT * FROM job_photos WHERE isPendingSync = 1")
    suspend fun getPendingPhotos(): List<PhotoEntity>
}
