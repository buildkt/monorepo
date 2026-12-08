package com.buildkt.pricetrack.feature.supermarketdetail

import android.content.Context
import android.content.ContextWrapper
import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SupermarketDetailSideEffectsTest {

    @Test
    fun `loadSupermarket returns Success when supermarket exists`() = runTest {
        val supermarket = Supermarket(id = "s123", name = "Test Market", logoUri = "", mapsLink = "http://maps")
        val fakeRepo = FakeSupermarketRepository(supermarketMap = mapOf("s123" to supermarket))
        val sideEffects = SupermarketDetailSideEffects(createFakeContext(), fakeRepo)

        val result = sideEffects.loadSupermarket.invoke(
            SupermarketDetailUiState(),
            SupermarketDetailIntent.LoadSupermarket("s123"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketDetailIntent.LoadSupermarketResult.Success)
        assertEquals(supermarket, intent.supermarket)
    }

    @Test
    fun `loadSupermarket returns Failure when supermarket is null`() = runTest {
        val fakeRepo = FakeSupermarketRepository()
        val sideEffects = SupermarketDetailSideEffects(createFakeContext(), fakeRepo)

        val result = sideEffects.loadSupermarket.invoke(
            SupermarketDetailUiState(),
            SupermarketDetailIntent.LoadSupermarket("missing"),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketDetailIntent.LoadSupermarketResult.Failure)
        assertEquals(AppError.Data.Local(type = AppError.Data.LocalType.NOT_FOUND), intent.error)
    }

    @Test
    fun `deleteSupermarket calls delete on repository and returns Success`() = runTest {
        val fakeRepo = FakeSupermarketRepository()
        val sideEffects = SupermarketDetailSideEffects(createFakeContext(), fakeRepo)

        val state = SupermarketDetailUiState(supermarketId = "s123")
        val result = sideEffects.deleteSupermarket.invoke(
            state,
            SupermarketDetailIntent.DeleteSupermarket,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketDetailIntent.DeleteSupermarketResult.Success)
        assertEquals("s123", intent.supermarketId)
        assertEquals("s123", fakeRepo.deletedId)
    }

    @Test
    fun `deleteSupermarket returns Failure on error`() = runTest {
        val error = AppError.Unknown(Exception("Delete failed"))
        val fakeRepo = FakeSupermarketRepository(deleteError = AppErrorException(error))
        val sideEffects = SupermarketDetailSideEffects(createFakeContext(), fakeRepo)

        val state = SupermarketDetailUiState(supermarketId = "s123")
        val result = sideEffects.deleteSupermarket.invoke(
            state,
            SupermarketDetailIntent.DeleteSupermarket,
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketDetailIntent.DeleteSupermarketResult.Failure)
        assertEquals(error, intent.error)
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

private fun createFakeContext(): Context = allocateInstance(ContextWrapper::class.java)

private class FakeSupermarketRepository(
    private val supermarketMap: Map<String, Supermarket> = emptyMap(),
    private val deleteError: Exception? = null,
) : SupermarketRepository {
    var deletedId: String? = null

    override suspend fun getAll(): List<Supermarket> = supermarketMap.values.toList()
    override suspend fun getById(id: String): Supermarket? = supermarketMap[id]
    override suspend fun create(supermarket: Supermarket): Supermarket = supermarket
    override suspend fun update(supermarket: Supermarket) {}
    override suspend fun delete(id: String) {
        deleteError?.let { throw it }
        deletedId = id
    }
}
