package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import com.buildkt.pricetrack.data.local.SupermarketEntity
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.Supermarket
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PriceAndSupermarketEntityTest {

    @Test
    fun `PriceEntity converts to domain ProductPrice correctly`() {
        val entity = PriceEntity(
            id = "price_1",
            productId = "prod_1",
            supermarketId = "sm_1",
            amountCents = 299L,
            recordedAtMillis = 5000L,
            updatedAtMillis = 6000L,
            pendingSyncState = PendingSyncState.SYNCED,
            isDeleted = false
        )

        val price = entity.toDomain()

        assertEquals("price_1", price.id)
        assertEquals("prod_1", price.productId)
        assertEquals("sm_1", price.supermarketId)
        assertEquals(299L, price.amountCents)
        assertEquals(5000L, price.recordedAtMillis)
    }

    @Test
    fun `ProductPrice converts to PriceEntity correctly`() {
        val price = ProductPrice(
            id = "price_2",
            productId = "prod_2",
            supermarketId = "sm_2",
            amountCents = 450L,
            recordedAtMillis = 7000L
        )

        val entity = price.toEntity(
            updatedAtMillis = 8000L,
            pendingSyncState = PendingSyncState.PENDING_CREATE,
            isDeleted = false
        )

        assertEquals("price_2", entity.id)
        assertEquals("prod_2", entity.productId)
        assertEquals("sm_2", entity.supermarketId)
        assertEquals(450L, entity.amountCents)
        assertEquals(7000L, entity.recordedAtMillis)
        assertEquals(8000L, entity.updatedAtMillis)
        assertEquals(PendingSyncState.PENDING_CREATE, entity.pendingSyncState)
        assertFalse(entity.isDeleted)
    }

    @Test
    fun `SupermarketEntity converts to domain Supermarket correctly`() {
        val entity = SupermarketEntity(
            id = "sm_1",
            name = "Supermarket One",
            logoUri = "logo.png",
            mapsLink = "https://maps.google.com",
            userId = "user_1",
            updatedAtMillis = 9000L,
            pendingSyncState = PendingSyncState.SYNCED,
            isDeleted = false
        )

        val domain = entity.toDomain()

        assertEquals("sm_1", domain.id)
        assertEquals("Supermarket One", domain.name)
        assertEquals("logo.png", domain.logoUri)
        assertEquals("https://maps.google.com", domain.mapsLink)
        assertTrue(domain.isCustom)
    }

    @Test
    fun `Supermarket converts to SupermarketEntity correctly`() {
        val supermarket = Supermarket(
            id = "sm_2",
            name = "Supermarket Two",
            logoUri = "logo2.png",
            mapsLink = "https://maps.google.com/2",
            isCustom = false
        )

        val entity = supermarket.toEntity(
            userId = null,
            updatedAtMillis = 10000L,
            pendingSyncState = PendingSyncState.PENDING_UPDATE,
            isDeleted = false
        )

        assertEquals("sm_2", entity.id)
        assertEquals("Supermarket Two", entity.name)
        assertEquals("logo2.png", entity.logoUri)
        assertEquals("https://maps.google.com/2", entity.mapsLink)
        assertEquals(10000L, entity.updatedAtMillis)
        assertEquals(PendingSyncState.PENDING_UPDATE, entity.pendingSyncState)
        assertFalse(entity.isDeleted)
    }
}
