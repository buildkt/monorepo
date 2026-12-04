package com.buildkt.pricetrack.data.local

enum class PendingSyncState {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
}
