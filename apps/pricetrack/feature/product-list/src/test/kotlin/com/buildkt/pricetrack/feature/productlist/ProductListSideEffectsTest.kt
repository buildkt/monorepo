package com.buildkt.pricetrack.feature.productlist

import androidx.paging.PagingData
import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProductListSideEffectsTest {

    @Test
    fun `handleSavedState creates PromptForRestoreDeletedProduct`() = runTest {
        val sideEffects = ProductListSideEffectsImpl(FakeProductRepository())
        val intent = ProductListIntent.HandleSavedState(
            ProductListSavedState.ProductDeleted("p123")
        )

        val result = sideEffects.handleSavedState.invoke(ProductListUiState(), intent)

        assertTrue(result is SideEffectResult.NewIntent)
        val resultIntent = result.intent
        assertTrue(resultIntent is ProductListIntent.PromptForRestoreDeletedProduct)
        assertEquals("p123", resultIntent.productId)
    }

    @Test
    fun `loadProductList returns Success with paged flow`() = runTest {
        val fakeRepo = FakeProductRepository()
        val sideEffects = ProductListSideEffectsImpl(fakeRepo)

        val result = sideEffects.loadProductList.invoke(
            ProductListUiState(),
            ProductListIntent.LoadProductList,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val resultIntent = result.intent
        assertTrue(resultIntent is ProductListIntent.LoadProductListResult.Success)
    }

    @Test
    fun `restoreProduct returns Success when restored product is non-null`() = runTest {
        val restored = Product(id = "p123", name = "Milk", helperText = null)
        val fakeRepo = FakeProductRepository(restoredProduct = restored)
        val sideEffects = ProductListSideEffectsImpl(fakeRepo)

        val result = sideEffects.restoreDeletedProductAccepted.invoke(
            ProductListUiState(),
            ProductListIntent.RestoreDeletedProductAccepted("p123"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val resultIntent = result.intent
        assertTrue(resultIntent is ProductListIntent.RestoreDeletedProductResult.Success)
        assertEquals(restored, resultIntent.product)
    }

    @Test
    fun `restoreProduct returns Failure when restored product is null`() = runTest {
        val fakeRepo = FakeProductRepository(restoredProduct = null)
        val sideEffects = ProductListSideEffectsImpl(fakeRepo)

        val result = sideEffects.restoreDeletedProductAccepted.invoke(
            ProductListUiState(),
            ProductListIntent.RestoreDeletedProductAccepted("p123"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val resultIntent = result.intent
        assertTrue(resultIntent is ProductListIntent.RestoreDeletedProductResult.Failure)
        assertEquals("p123", resultIntent.productId)
    }
}

private class FakeProductRepository(
    private val restoredProduct: Product? = null,
) : ProductRepository {
    override fun getPagedAll(query: String?, brand: String?): Flow<PagingData<Product>> =
        flowOf(PagingData.empty())

    override suspend fun getBrands(): List<String> = emptyList()
    override suspend fun getProductById(id: String): Product? = null
    override suspend fun getProductInfoByBarcode(barcode: String): ProductInfo? = null

    override suspend fun create(
        name: String,
        helperText: String?,
        barcode: String?,
        brand: String?,
        imageBytes: ByteArray?,
        contentType: String?,
    ): Product = Product("id", name, helperText)

    override suspend fun update(product: Product, imageBytes: ByteArray?, contentType: String?) {}
    override suspend fun delete(id: String) {}
    override suspend fun restore(productId: String): Product? = restoredProduct
}
