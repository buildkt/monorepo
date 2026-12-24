package com.buildkt.habittrack.data.local

/**
 * What a row still has to send to a backend. HabitTrack has none yet, so rows stay pending: a later one can then
 * upload everything.
 */
enum class PendingSyncState {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
    ;

    /** The state after an edit: a row the backend has never seen is still to be created, not updated. */
    fun afterUpdate(): PendingSyncState = if (this == PENDING_CREATE) PENDING_CREATE else PENDING_UPDATE
}
