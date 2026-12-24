package com.buildkt.pricetrack.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert

/** How far this device has pulled the server's changes: one row, or none before the first pull. */
@Entity(tableName = "sync_state")
data class SyncStateEntity(@PrimaryKey val id: Int = 0, val cursor: String)

@Dao
interface SyncStateDao {

    @Query("SELECT `cursor` FROM sync_state WHERE id = 0")
    suspend fun getCursor(): String?

    @Upsert
    suspend fun save(state: SyncStateEntity)
}

/**
 * When an edit made now happened, for last-write-wins: always after the row's [previous] edit, even if the device's
 * clock is behind the one that made it.
 */
fun editTime(previous: Long?): Long = maxOf(System.currentTimeMillis(), (previous ?: 0) + 1)
