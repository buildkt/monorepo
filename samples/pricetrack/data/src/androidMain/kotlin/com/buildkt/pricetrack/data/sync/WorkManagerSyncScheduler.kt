package com.buildkt.pricetrack.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Syncs with [SyncWorker], which WorkManager also runs when the app is closed. */
class WorkManagerSyncScheduler @Inject constructor(@param:ApplicationContext private val context: Context) :
    SyncScheduler {

    override fun requestSync() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            // REPLACE, not KEEP: a running sync that already sent its edits wouldn't send the one just made
            WorkManager.getInstance(context).enqueueUniqueWork(
                SYNC_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                syncRequest,
            )
        } catch (_: IllegalStateException) {
            // WorkManager isn't initialized in unit tests
        }
    }

    private companion object {
        const val SYNC_WORK_NAME = "pricetrack_sync_work"
    }
}
