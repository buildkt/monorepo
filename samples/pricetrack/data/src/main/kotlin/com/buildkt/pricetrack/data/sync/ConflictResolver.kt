package com.buildkt.pricetrack.data.sync

import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.SupermarketEntity

object ConflictResolver {

    /**
     * Resolves conflict between local [ProductEntity] and remote [ProductEntity].
     * Returns the winning [ProductEntity], or `null` if the item should be deleted locally.
     */
    fun resolveProduct(local: ProductEntity?, remote: ProductEntity): ProductEntity? {
        if (local == null) {
            return remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }

        if (local.pendingSyncState == PendingSyncState.SYNCED) {
            return remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }

        return if (local.updatedAtMillis > remote.updatedAtMillis) {
            local
        } else {
            remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }
    }

    /**
     * Resolves conflict between local [PriceEntity] and remote [PriceEntity].
     */
    fun resolvePrice(local: PriceEntity?, remote: PriceEntity): PriceEntity? {
        if (local == null) {
            return remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }

        if (local.pendingSyncState == PendingSyncState.SYNCED) {
            return remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }

        return if (local.updatedAtMillis > remote.updatedAtMillis) {
            local
        } else {
            remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }
    }

    /**
     * Resolves conflict between local [SupermarketEntity] and remote [SupermarketEntity].
     */
    fun resolveSupermarket(local: SupermarketEntity?, remote: SupermarketEntity): SupermarketEntity? {
        if (local == null) {
            return remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }

        if (local.pendingSyncState == PendingSyncState.SYNCED) {
            return remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }

        return if (local.updatedAtMillis > remote.updatedAtMillis) {
            local
        } else {
            remote.copy(pendingSyncState = PendingSyncState.SYNCED)
        }
    }
}
