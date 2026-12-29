package com.buildkt.pricetrack.data.sync

import com.buildkt.pricetrack.data.local.TokensUnavailableException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Syncs while the desktop app is open: when it starts, after each edit, and every [INTERVAL] for changes made
 * elsewhere. Edits still unsent when the app closes are in the database, so they go out the next time it opens.
 *
 * A JVM can't tell when the network comes back. Trying again after a failure does the same job: at most
 * [MAX_RETRY_DELAY] after the network is back, the edits are on their way.
 *
 * @param syncNow [SyncManager.syncNow]
 */
class DesktopSyncScheduler(private val syncNow: suspend () -> Unit) : SyncScheduler {

    /** Holds one request: however many edits are made during a sync, one more sync sends them all. */
    private val requests = Channel<Unit>(Channel.CONFLATED)

    override fun requestSync() {
        requests.trySend(Unit)
    }

    /** The loop. Launch it once, in the application's scope; it runs until it's cancelled. */
    suspend fun run(): Nothing {
        var retryDelay = FIRST_RETRY_DELAY
        while (true) {
            val nextSync = try {
                syncNow()
                retryDelay = FIRST_RETRY_DELAY
                INTERVAL
            } catch (e: CancellationException) {
                throw e
            } catch (_: TokensUnavailableException) {
                // Trying again by itself could show the user a password prompt from the credential store each time
                null
            } catch (_: Exception) {
                retryDelay.also { retryDelay = minOf(retryDelay * 2, MAX_RETRY_DELAY) }
            }
            if (nextSync == null) requests.receive() else withTimeoutOrNull(nextSync) { requests.receive() }
        }
    }

    companion object {
        val INTERVAL = 5.minutes
        val FIRST_RETRY_DELAY = 5.seconds
        val MAX_RETRY_DELAY = 1.minutes
    }
}
