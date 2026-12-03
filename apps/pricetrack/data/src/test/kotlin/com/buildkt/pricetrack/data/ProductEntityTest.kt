package com.buildkt.pricetrack.data

import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.toEntity
import com.buildkt.pricetrack.domain.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ProductEntityTest {

    @Test
    fun `ProductEntity converts to domain Product correctly`() {
        val entity = ProductEntity(
            id = "prod_1",
            name = "Milk",
            helperText = "1L",
            barcode = "123456",
            brand = "FarmFresh",
            imagePath = "milk.jpg",
            updatedAtMillis = 1000L,
            pendingSyncState = PendingSyncState.SYNCED,
            isDeleted = false
        )

        val domain = entity.toDomain(imageUrl = "https://example.com/milk.jpg")

        assertEquals("prod_1", domain.id)
        assertEquals("Milk", domain.name)
        assertEquals("1L", domain.helperText)
        assertEquals("123456", domain.barcode)
        assertEquals("FarmFresh", domain.brand)
        assertEquals("https://example.com/milk.jpg", domain.imageUrl)
    }

    @Test
    fun `Domain Product converts to ProductEntity correctly`() {
        val product = Product(
            id = "prod_2",
            name = "Bread",
            helperText = "Whole Wheat",
            barcode = "654321",
            brand = "Bakery",
            imageUrl = "https://example.com/bread.jpg",
            imagePath = "bread.jpg"
        )

        val entity = product.toEntity(
            updatedAtMillis = 2000L,
            pendingSyncState = PendingSyncState.PENDING_CREATE,
            isDeleted = false
        )

        assertEquals("prod_2", entity.id)
        assertEquals("Bread", entity.name)
        assertEquals("Whole Wheat", entity.helperText)
        assertEquals("654321", entity.barcode)
        assertEquals("Bakery", entity.brand)
        assertEquals("bread.jpg", entity.imagePath)
        assertEquals(2000L, entity.updatedAtMillis)
        assertEquals(PendingSyncState.PENDING_CREATE, entity.pendingSyncState)
        assertFalse(entity.isDeleted)
    }
}
