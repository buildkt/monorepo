package com.buildkt.pricetrack.feature.supermarketform

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SupermarketFormSideEffectsTest {

    private val fakeRepo = FakeSupermarketRepository()
    private val sideEffects = SupermarketFormSideEffectsImpl(fakeRepo)

    @Test
    fun `validateSupermarketName validates blank name`() = runTest {
        val state = SupermarketFormUiState(name = "   ")
        val result = sideEffects.nameChanged.invoke(state, SupermarketFormIntent.NameChanged("   "))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketFormIntent.NameValidationError)
        assertEquals(NameValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `validateSupermarketName returns null error when name valid`() = runTest {
        val state = SupermarketFormUiState(name = "Market 1")
        val result = sideEffects.nameChanged.invoke(state, SupermarketFormIntent.NameChanged("Market 1"))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketFormIntent.NameValidationError)
        assertNull(intent.error)
    }

    @Test
    fun `validateSupermarketMapsLink validates blank maps link`() = runTest {
        val state = SupermarketFormUiState(mapsLink = "   ")
        val result = sideEffects.mapsLinkChanged.invoke(state, SupermarketFormIntent.MapsLinkChanged("   "))

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketFormIntent.MapsLinkValidationError)
        assertEquals(MapsLinkValidationErrorType.REQUIRED, intent.error)
    }

    @Test
    fun `loadSupermarket with null id returns NoOp`() = runTest {
        val result = sideEffects.loadSupermarket.invoke(
            SupermarketFormUiState(),
            SupermarketFormIntent.LoadSupermarket(null),
        )

        assertTrue(result is SideEffectResult.NoOp)
    }

    @Test
    fun `loadSupermarket returns Success when supermarket exists`() = runTest {
        val supermarket = Supermarket(id = "s123", name = "Test", logoUri = "logo.png", mapsLink = "http://maps")
        fakeRepo.supermarkets["s123"] = supermarket

        val result = sideEffects.loadSupermarket.invoke(
            SupermarketFormUiState(),
            SupermarketFormIntent.LoadSupermarket("s123"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketFormIntent.LoadSupermarketResult.Success)
        assertEquals("Test", intent.name)
        assertEquals("logo.png", intent.logoUri)
        assertEquals("http://maps", intent.mapsLink)
    }

    @Test
    fun `saveSupermarket returns FieldsValidationError when form invalid`() = runTest {
        val invalidState = SupermarketFormUiState(name = "", mapsLink = "")
        val result = sideEffects.saveChanges.invoke(invalidState, SupermarketFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is SupermarketFormIntent.SaveChangesResult.FieldsValidationError)
    }

    @Test
    fun `saveSupermarket creates new supermarket when editingSupermarketId is null`() = runTest {
        val validState = SupermarketFormUiState(
            name = "New Market",
            logoUri = "logo.png",
            mapsLink = "http://maps",
            editingSupermarketId = null,
        )

        val result = sideEffects.saveChanges.invoke(validState, SupermarketFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is SupermarketFormIntent.SaveChangesResult.Success)
        assertEquals("New Market", fakeRepo.createdSupermarket?.name)
    }

    @Test
    fun `saveSupermarket updates existing supermarket when editingSupermarketId is present`() = runTest {
        val validState = SupermarketFormUiState(
            name = "Updated Market",
            logoUri = "logo.png",
            mapsLink = "http://maps",
            editingSupermarketId = "s123",
        )

        val result = sideEffects.saveChanges.invoke(validState, SupermarketFormIntent.SaveChanges)

        assertTrue(result is SideEffectResult.NewIntent)
        assertTrue(result.intent is SupermarketFormIntent.SaveChangesResult.Success)
        assertEquals("s123", fakeRepo.updatedSupermarket?.id)
        assertEquals("Updated Market", fakeRepo.updatedSupermarket?.name)
    }
}

private class FakeSupermarketRepository : SupermarketRepository {
    val supermarkets = mutableMapOf<String, Supermarket>()
    var createdSupermarket: Supermarket? = null
    var updatedSupermarket: Supermarket? = null

    override suspend fun getAll(): List<Supermarket> = supermarkets.values.toList()
    override suspend fun getById(id: String): Supermarket? = supermarkets[id]

    override suspend fun create(supermarket: Supermarket): Supermarket {
        createdSupermarket = supermarket
        return supermarket
    }

    override suspend fun update(supermarket: Supermarket) {
        updatedSupermarket = supermarket
    }

    override suspend fun delete(id: String) {}
}
