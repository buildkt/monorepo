package com.buildkt.pricetrack.feature.productsearch

import androidx.paging.PagingData
import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProductSearchSideEffectsTest {

    @Test
    fun `triggerSearch returns Success with paged results`() = runTest {
        val fakeRepo = FakeProductRepository()
        val sideEffects = ProductSearchSideEffectsImpl(fakeRepo)

        val state = ProductSearchUiState(query = "milk", selectedBrand = "BrandA")
        val result = sideEffects.triggerSearch.invoke(state, ProductSearchIntent.TriggerSearch)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductSearchIntent.SearchResult.Success)
        assertEquals("milk", fakeRepo.lastQuery)
        assertEquals("BrandA", fakeRepo.lastBrand)
    }

    @Test
    fun `triggerSearch returns Failure on exception`() = runTest {
        val error = AppError.Unknown(Exception("Search failed"))
        val fakeRepo = FakeProductRepository(searchError = AppErrorException(error))
        val sideEffects = ProductSearchSideEffectsImpl(fakeRepo)

        val result = sideEffects.triggerSearch.invoke(
            ProductSearchUiState(),
            ProductSearchIntent.TriggerSearch,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductSearchIntent.SearchResult.Failure)
        assertEquals(error, intent.error)
    }

    @Test
    fun `loadBrands returns Success with brands`() = runTest {
        val brands = listOf("BrandA", "BrandB")
        val fakeRepo = FakeProductRepository(brands = brands)
        val sideEffects = ProductSearchSideEffectsImpl(fakeRepo)

        val result = sideEffects.loadBrands.invoke(
            ProductSearchUiState(),
            ProductSearchIntent.LoadBrands,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductSearchIntent.LoadBrandsResult.Success)
        assertEquals(brands, intent.brands)
    }

    @Test
    fun `loadBrands returns Failure on exception`() = runTest {
        val error = AppError.Unknown(Exception("Failed"))
        val fakeRepo = FakeProductRepository(brandsError = AppErrorException(error))
        val sideEffects = ProductSearchSideEffectsImpl(fakeRepo)

        val result = sideEffects.loadBrands.invoke(
            ProductSearchUiState(),
            ProductSearchIntent.LoadBrands,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductSearchIntent.LoadBrandsResult.Failure)
        assertEquals(error, intent.error)
    }
}

private class FakeProductRepository(
    private val brands: List<String> = emptyList(),
    private val searchError: Exception? = null,
    private val brandsError: Exception? = null,
) : ProductRepository {
    var lastQuery: String? = null
    var lastBrand: String? = null

    override fun getPagedAll(query: String?, brand: String?): Flow<PagingData<Product>> {
        searchError?.let { throw it }
        lastQuery = query
        lastBrand = brand
        return flowOf(PagingData.empty())
    }

    override suspend fun getBrands(): List<String> {
        brandsError?.let { throw it }
        return brands
    }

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
    override suspend fun restore(productId: String): Product? = null
}
