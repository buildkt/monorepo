package com.buildkt.habittrack.domain.repository

import com.buildkt.habittrack.domain.ActiveTimer
import kotlinx.coroutines.flow.Flow

/** The session being timed. It outlives the app's process. */
interface TimerRepository {

    /** The session and every change to it, or `null` while there's none. */
    fun observeActive(): Flow<ActiveTimer?>

    /** Replaces the session, if there's one. */
    suspend fun save(timer: ActiveTimer)

    suspend fun clear()
}
