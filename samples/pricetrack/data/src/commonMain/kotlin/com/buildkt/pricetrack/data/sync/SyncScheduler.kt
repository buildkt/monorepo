package com.buildkt.pricetrack.data.sync

/** Runs [SyncManager] in the background: WorkManager on Android, a loop while the app is open on desktop. */
interface SyncScheduler {

    /** Syncs in the background as soon as there's a network. Returns at once. */
    fun requestSync()
}
