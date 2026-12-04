package com.buildkt.pricetrack.data.sync

import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.SupermarketEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ConflictResolverTest {

    @Test
    fun `resolveProduct when local is null returns remote synced`() {
        val remote = ProductEntity(
            id = "p1",
            name = "Remote Product",
            helperText = "1L",
            updatedAtMillis = 1000L,
            pendingSyncState = PendingSyncState.SYNCED,
        )

        val resolved = ConflictResolver.resolveProduct(local = null, remote = remote)

        assertNotNull(resolved)
        assertEquals("Remote Product", resolved.name)
        assertEquals(PendingSyncState.SYNCED, resolved.pendingSyncState)
    }

    @Test
    fun `resolveProduct when local is SYNCED returns remote`() {
        val local = ProductEntity(
            id = "p1",
            name = "Old Local",
            helperText = null,
            updatedAtMillis = 500L,
            pendingSyncState = PendingSyncState.SYNCED,
        )
        val remote = ProductEntity(
            id = "p1",
            name = "New Remote",
            helperText = null,
            updatedAtMillis = 1000L,
            pendingSyncState = PendingSyncState.SYNCED,
        )

        val resolved = ConflictResolver.resolveProduct(local, remote)

        assertNotNull(resolved)
        assertEquals("New Remote", resolved.name)
    }

    @Test
    fun `resolveProduct when local is pending and newer returns local`() {
        val local = ProductEntity(
            id = "p1",
            name = "Newer Local Offline Edit",
            helperText = null,
            updatedAtMillis = 2000L,
            pendingSyncState = PendingSyncState.PENDING_UPDATE,
        )
        val remote = ProductEntity(
            id = "p1",
            name = "Older Remote",
            helperText = null,
            updatedAtMillis = 1000L,
            pendingSyncState = PendingSyncState.SYNCED,
        )

        val resolved = ConflictResolver.resolveProduct(local, remote)

        assertNotNull(resolved)
        assertEquals("Newer Local Offline Edit", resolved.name)
        assertEquals(PendingSyncState.PENDING_UPDATE, resolved.pendingSyncState)
    }

    @Test
    fun `resolveProduct when remote is newer than pending local returns remote`() {
        val local = ProductEntity(
            id = "p1",
            name = "Older Local Offline Edit",
            helperText = null,
            updatedAtMillis = 500L,
            pendingSyncState = PendingSyncState.PENDING_UPDATE,
        )
        val remote = ProductEntity(
            id = "p1",
            name = "Newer Remote",
            helperText = null,
            updatedAtMillis = 2000L,
            pendingSyncState = PendingSyncState.SYNCED,
        )

        val resolved = ConflictResolver.resolveProduct(local, remote)

        assertNotNull(resolved)
        assertEquals("Newer Remote", resolved.name)
        assertEquals(PendingSyncState.SYNCED, resolved.pendingSyncState)
    }

    @Test
    fun `resolvePrice when local is pending and newer returns local`() {
        val local = PriceEntity(
            id = "pr1",
            productId = "p1",
            supermarketId = "s1",
            amountCents = 150,
            recordedAtMillis = 1000L,
            updatedAtMillis = 2000L,
            pendingSyncState = PendingSyncState.PENDING_UPDATE,
        )
        val remote = PriceEntity(
            id = "pr1",
            productId = "p1",
            supermarketId = "s1",
            amountCents = 200,
            recordedAtMillis = 1000L,
            updatedAtMillis = 1000L,
            pendingSyncState = PendingSyncState.SYNCED,
        )

        val resolved = ConflictResolver.resolvePrice(local, remote)

        assertNotNull(resolved)
        assertEquals(150, resolved.amountCents)
        assertEquals(PendingSyncState.PENDING_UPDATE, resolved.pendingSyncState)
    }

    @Test
    fun `resolveSupermarket when remote is newer returns remote`() {
        val local = SupermarketEntity(
            id = "s1",
            name = "Old Local Market",
            logoUri = "",
            mapsLink = "",
            userId = null,
            updatedAtMillis = 500L,
            pendingSyncState = PendingSyncState.PENDING_UPDATE,
        )
        val remote = SupermarketEntity(
            id = "s1",
            name = "New Remote Market",
            logoUri = "",
            mapsLink = "",
            userId = null,
            updatedAtMillis = 1500L,
            pendingSyncState = PendingSyncState.SYNCED,
        )

        val resolved = ConflictResolver.resolveSupermarket(local, remote)

        assertNotNull(resolved)
        assertEquals("New Remote Market", resolved.name)
        assertEquals(PendingSyncState.SYNCED, resolved.pendingSyncState)
    }
}
