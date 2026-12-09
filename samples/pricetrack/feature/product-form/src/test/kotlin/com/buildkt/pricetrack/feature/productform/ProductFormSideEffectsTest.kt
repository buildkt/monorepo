package com.buildkt.pricetrack.feature.productform

import android.content.ContextWrapper
import androidx.paging.PagingData
import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductInfo
import com.buildkt.pricetrack.domain.repository.ProductRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class ProductFormSideEffectsTest {

    private val fakeRepo = FakeProductRepository()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val testDispatcher = UnconfinedTestDispatcher()
    private val fakeContext = allocateInstance(ContextWrapper::class.java)

    private val sideEffects = ProductFormSideEffectsImpl(
        productRepository = fakeRepo,
        context = fakeContext,
        ioDispatcher = testDispatcher,
    )

    @Test
    fun `validateProductNames returns error when both helperText and name are blank`() = runTest {
        val state = ProductFormUiState(helperText = "  ", name = "  ")
        val result = sideEffects.helperTextChanged.invoke(state, ProductFormIntent.HelperTextChanged(" "))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductFormIntent.NameChangeValidationError)
        assertEquals(NameValidationErrorType.NAME_OR_HELPER_TEXT_REQUIRED, intent.error)
    }

    @Test
    fun `validateProductNames returns null error when name is present`() = runTest {
        val state = ProductFormUiState(helperText = "", name = "Coffee")
        val result = sideEffects.nameChanged.invoke(state, ProductFormIntent.NameChanged("Coffee"))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductFormIntent.NameChangeValidationError)
        assertNull(intent.error)
    }

    @Test
    fun `takePhotoClicked returns NoOp when the capture file can't be created`() = runTest {
        val result = sideEffects.takePhotoClicked.invoke(
            ProductFormUiState(),
            ProductFormIntent.TakePhotoClicked,
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `loadProduct with null productId returns NoOp`() = runTest {
        val result = sideEffects.loadProduct.invoke(
            ProductFormUiState(),
            ProductFormIntent.LoadProduct(null),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `loadProduct returns Success when product exists`() = runTest {
        val product = Product("p1", "Coffee", "500g", "12345", "BrandX", imageUrl = "img.jpg")
        fakeRepo.products["p1"] = product

        val result = sideEffects.loadProduct.invoke(
            ProductFormUiState(),
            ProductFormIntent.LoadProduct("p1"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductFormIntent.LoadProductResult.Success)
        assertEquals("Coffee", intent.name)
        assertEquals("500g", intent.helperText)
        assertEquals("12345", intent.barcode)
        assertEquals("BrandX", intent.brand)
        assertEquals("img.jpg", intent.imageUrl)
    }

    @Test
    fun `lookupBarcode returns Success when info found`() = runTest {
        fakeRepo.barcodes["123"] = ProductInfo("123", "Found Product", "BrandY", "found.png")

        val result = sideEffects.barcodeScanned.invoke(
            ProductFormUiState(),
            ProductFormIntent.BarcodeScanned("123"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is ProductFormIntent.BarcodeLookupResult.Success)
        assertEquals("Found Product", intent.name)
        assertEquals("BrandY", intent.brand)
    }

    @Test
    fun `saveProduct creates new product when editingProductId is null`() = runTest {
        val state = ProductFormUiState(
            name = "New Product",
            helperText = "1kg",
            brand = "Brand",
            editingProductId = null,
        )

        val result = sideEffects.saveChanges.invoke(state, ProductFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is ProductFormIntent.SaveChangesResult.Success)
        assertEquals("New Product", fakeRepo.createdName)
        assertEquals("1kg", fakeRepo.createdHelperText)
    }

    @Test
    fun `saveProduct updates product when editingProductId is present`() = runTest {
        val state = ProductFormUiState(
            name = "Updated Product",
            helperText = "1kg",
            editingProductId = "p123",
        )

        val result = sideEffects.saveChanges.invoke(state, ProductFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is ProductFormIntent.SaveChangesResult.Success)
        assertEquals("p123", fakeRepo.updatedProduct?.id)
        assertEquals("Updated Product", fakeRepo.updatedProduct?.name)
    }
}

private fun <T> allocateInstance(clazz: Class<T>): T {
    val unsafeClass = Class.forName("sun.misc.Unsafe")
    val field = unsafeClass.getDeclaredField("theUnsafe")
    field.isAccessible = true
    val unsafe = field.get(null)
    val allocateMethod = unsafeClass.getMethod("allocateInstance", Class::class.java)
    @Suppress("UNCHECKED_CAST")
    return allocateMethod.invoke(unsafe, clazz) as T
}

private class FakeProductRepository : ProductRepository {
    val products = mutableMapOf<String, Product>()
    val barcodes = mutableMapOf<String, ProductInfo>()

    var createdName: String? = null
    var createdHelperText: String? = null
    var updatedProduct: Product? = null

    override fun getPagedAll(query: String?, brand: String?): Flow<PagingData<Product>> = flowOf(PagingData.empty())
    override suspend fun getBrands(): List<String> = emptyList()
    override suspend fun getProductById(id: String): Product? = products[id]
    override suspend fun getProductInfoByBarcode(barcode: String): ProductInfo? = barcodes[barcode]

    override suspend fun create(
        name: String,
        helperText: String?,
        barcode: String?,
        brand: String?,
        imageBytes: ByteArray?,
        contentType: String?,
    ): Product {
        createdName = name
        createdHelperText = helperText
        return Product("id", name, helperText)
    }

    override suspend fun update(product: Product, imageBytes: ByteArray?, contentType: String?) {
        updatedProduct = product
    }

    override suspend fun delete(id: String) {}
    override suspend fun restore(productId: String): Product? = null
}
