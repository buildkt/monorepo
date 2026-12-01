package com.buildkt.pricetrack.feature.productdetail

import androidx.paging.PagingData
import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class ProductDetailSideEffectsTest {

    @Test
    fun `loadProductDetail returns Success when product exists`() = runTest {
        val product = Product(id = "p1", name = "Milk", helperText = "1L")
        val price = PriceWithSupermarket(
            price = ProductPrice("pr1", "p1", "s1", 150, 1000L),
            supermarket = Supermarket("s1", "Market", "", "")
        )
        val fakeProdRepo = FakeProductRepository(productMap = mapOf("p1" to product))
        val fakePriceRepo = FakePriceRepository(priceMap = mapOf("p1" to listOf(price)))

        val sideEffects = ProductDetailSideEffectsImpl(fakeProdRepo, fakePriceRepo)

        val result = sideEffects.loadProduct.invoke(
            ProductDetailUiState(),
            ProductDetailIntent.LoadProduct("p1"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductDetailIntent.LoadProductResult.Success)
        assertEquals(product, intent.product)
        assertEquals(listOf(price), intent.prices)
    }

    @Test
    fun `loadProductDetail returns Failure when product is missing`() = runTest {
        val fakeProdRepo = FakeProductRepository()
        val fakePriceRepo = FakePriceRepository()
        val sideEffects = ProductDetailSideEffectsImpl(fakeProdRepo, fakePriceRepo)

        val result = sideEffects.loadProduct.invoke(
            ProductDetailUiState(),
            ProductDetailIntent.LoadProduct("missing"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductDetailIntent.LoadProductResult.Failure)
        assertTrue(intent.error is AppError.Unknown)
    }

    @Test
    fun `deleteProduct deletes product and returns Success`() = runTest {
        val fakeProdRepo = FakeProductRepository()
        val fakePriceRepo = FakePriceRepository()
        val sideEffects = ProductDetailSideEffectsImpl(fakeProdRepo, fakePriceRepo)

        val state = ProductDetailUiState(productId = "p1")
        val result = sideEffects.deleteProduct.invoke(state, ProductDetailIntent.DeleteProduct)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductDetailIntent.DeleteProductResult.Success)
        assertEquals("p1", intent.productId)
        assertEquals("p1", fakeProdRepo.deletedId)
    }

    @Test
    fun `deleteProduct returns NoOp when productId is empty`() = runTest {
        val fakeProdRepo = FakeProductRepository()
        val fakePriceRepo = FakePriceRepository()
        val sideEffects = ProductDetailSideEffectsImpl(fakeProdRepo, fakePriceRepo)

        val state = ProductDetailUiState(productId = "")
        val result = sideEffects.deleteProduct.invoke(state, ProductDetailIntent.DeleteProduct)

        assertTrue(result is SideEffectResult.NoOp)
    }
}

private class FakeProductRepository(private val productMap: Map<String, Product> = emptyMap()) : ProductRepository {
    var deletedId: String? = null

    override fun getPagedAll(query: String?, brand: String?): Flow<PagingData<Product>> = flowOf(PagingData.empty())
    override suspend fun getBrands(): List<String> = emptyList()
    override suspend fun getProductById(id: String): Product? = productMap[id]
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
    override suspend fun delete(id: String) {
        deletedId = id
    }

    override suspend fun restore(productId: String): Product? = null
}

private class FakePriceRepository(private val priceMap: Map<String, List<PriceWithSupermarket>> = emptyMap()) :
    PriceRepository {
    override suspend fun getPricesForProduct(productId: String): List<PriceWithSupermarket> =
        priceMap[productId].orEmpty()

    override suspend fun getById(id: String): ProductPrice? = null
    override suspend fun create(price: ProductPrice): ProductPrice = price
    override suspend fun update(price: ProductPrice) {}
    override suspend fun delete(id: String) {}
}
