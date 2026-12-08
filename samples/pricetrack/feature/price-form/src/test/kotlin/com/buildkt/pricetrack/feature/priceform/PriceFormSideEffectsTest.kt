package com.buildkt.pricetrack.feature.priceform

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class PriceFormSideEffectsTest {

    @Test
    fun `validatePriceAmount validates blank amount`() = runTest {
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), FakePriceRepository())
        val state = PriceFormUiState(amountInput = "   ")

        val result = sideEffects.amountChanged.invoke(state, PriceFormIntent.AmountChanged("   "))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is PriceFormIntent.AmountValidationError)
        assertEquals(AmountValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `validatePriceAmount validates invalid amount format`() = runTest {
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), FakePriceRepository())
        val state = PriceFormUiState(amountInput = "abc")

        val result = sideEffects.amountChanged.invoke(state, PriceFormIntent.AmountChanged("abc"))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is PriceFormIntent.AmountValidationError)
        assertEquals(AmountValidationErrorType.INVALID_FORMAT, intent.error)
    }

    @Test
    fun `validatePriceAmount returns null error for valid amount`() = runTest {
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), FakePriceRepository())
        val state = PriceFormUiState(amountInput = "12.50")

        val result = sideEffects.amountChanged.invoke(state, PriceFormIntent.AmountChanged("12.50"))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is PriceFormIntent.AmountValidationError)
        assertNull(intent.error)
    }

    @Test
    fun `loadPriceForm returns Failure when no supermarkets exist`() = runTest {
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), FakePriceRepository())

        val result = sideEffects.loadPriceForm.invoke(
            PriceFormUiState(),
            PriceFormIntent.LoadPriceForm(productId = "p1", priceId = null),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is PriceFormIntent.LoadPriceFormResult.Failure)
        assertTrue(intent.error is AppError.Data)
    }

    @Test
    fun `loadPriceForm for new price returns Success with options`() = runTest {
        val sm = Supermarket(id = "s1", name = "Super 1", logoUri = "", mapsLink = "")
        val sideEffects = PriceFormSideEffectsImpl(
            FakeSupermarketRepository(supermarkets = listOf(sm)),
            FakePriceRepository(),
        )

        val result = sideEffects.loadPriceForm.invoke(
            PriceFormUiState(),
            PriceFormIntent.LoadPriceForm(productId = "p1", priceId = null),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is PriceFormIntent.LoadPriceFormResult.Success)
        assertEquals(1, intent.supermarkets.size)
        assertEquals("s1", intent.selectedSupermarket.id)
    }

    @Test
    fun `savePrice returns FieldsValidationError when form is invalid`() = runTest {
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), FakePriceRepository())

        val invalidState = PriceFormUiState(amountInput = "")
        val result = sideEffects.saveChanges.invoke(invalidState, PriceFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is PriceFormIntent.SaveChangesResult.FieldsValidationError)
    }

    @Test
    fun `savePrice creates new price when editingPriceId is null`() = runTest {
        val fakePriceRepo = FakePriceRepository()
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), fakePriceRepo)

        val validState = PriceFormUiState(
            amountInput = "10.50",
            selectedSupermarket = SupermarketOption("s1", "Super 1"),
            productId = "p1",
            editingPriceId = null,
        )

        val result = sideEffects.saveChanges.invoke(validState, PriceFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is PriceFormIntent.SaveChangesResult.Success)
        assertEquals(1050L, fakePriceRepo.createdPrice?.amountCents)
        assertEquals("p1", fakePriceRepo.createdPrice?.productId)
        assertEquals("s1", fakePriceRepo.createdPrice?.supermarketId)
    }

    @Test
    fun `deletePrice with null editingPriceId returns Failure`() = runTest {
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), FakePriceRepository())

        val result = sideEffects.deletePrice.invoke(PriceFormUiState(), PriceFormIntent.DeletePrice)

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is PriceFormIntent.DeletePriceResult.Failure)
    }

    @Test
    fun `deletePrice deletes price and returns Success`() = runTest {
        val fakePriceRepo = FakePriceRepository()
        val sideEffects = PriceFormSideEffectsImpl(FakeSupermarketRepository(), fakePriceRepo)

        val state = PriceFormUiState(editingPriceId = "pr123")
        val result = sideEffects.deletePrice.invoke(state, PriceFormIntent.DeletePrice)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is PriceFormIntent.DeletePriceResult.Success)
        assertEquals("pr123", fakePriceRepo.deletedId)
    }
}

private class FakeSupermarketRepository(private val supermarkets: List<Supermarket> = emptyList()) :
    SupermarketRepository {
    override suspend fun getAll(): List<Supermarket> = supermarkets
    override suspend fun getById(id: String): Supermarket? = null
    override suspend fun create(supermarket: Supermarket): Supermarket = supermarket
    override suspend fun update(supermarket: Supermarket) {}
    override suspend fun delete(id: String) {}
}

private class FakePriceRepository : PriceRepository {
    var createdPrice: ProductPrice? = null
    var deletedId: String? = null

    override suspend fun getPricesForProduct(productId: String): List<PriceWithSupermarket> = emptyList()
    override suspend fun getById(id: String): ProductPrice? = null

    override suspend fun create(price: ProductPrice): ProductPrice {
        createdPrice = price
        return price
    }

    override suspend fun update(price: ProductPrice) {}
    override suspend fun delete(id: String) {
        deletedId = id
    }
}
