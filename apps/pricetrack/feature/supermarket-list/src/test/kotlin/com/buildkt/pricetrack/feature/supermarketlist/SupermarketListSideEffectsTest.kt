package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.mvi.SideEffectResult
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SupermarketListSideEffectsTest {

    @Test
    fun `loadSupermarketList returns Success with supermarkets`() = runTest {
        val supermarkets = listOf(Supermarket(id = "s1", name = "Market 1", logoUri = "", mapsLink = ""))
        val fakeRepo = FakeSupermarketRepository(supermarkets = supermarkets)
        val sideEffects = SupermarketListSideEffects(fakeRepo)

        val result = sideEffects.loadSupermarketList.invoke(
            SupermarketListUiState(),
            SupermarketListIntent.LoadSupermarketList(),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketListIntent.LoadSupermarketsResult.Success)
        assertEquals(supermarkets, intent.supermarkets)
    }

    @Test
    fun `loadSupermarketList returns Failure on exception`() = runTest {
        val error = AppError.Unknown(Exception("Failed"))
        val fakeRepo = FakeSupermarketRepository(getAllError = AppErrorException(error))
        val sideEffects = SupermarketListSideEffects(fakeRepo)

        val result = sideEffects.loadSupermarketList.invoke(
            SupermarketListUiState(),
            SupermarketListIntent.LoadSupermarketList(),
        )

        assertTrue(result is SideEffectResult.NewIntent)
        val intent = result.intent
        assertTrue(intent is SupermarketListIntent.LoadSupermarketsResult.Failure)
        assertEquals(error, intent.error)
    }
}

private class FakeSupermarketRepository(
    private val supermarkets: List<Supermarket> = emptyList(),
    private val getAllError: Exception? = null,
) : SupermarketRepository {
    override suspend fun getAll(): List<Supermarket> {
        getAllError?.let { throw it }
        return supermarkets
    }

    override suspend fun getById(id: String): Supermarket? = null
    override suspend fun create(supermarket: Supermarket): Supermarket = supermarket
    override suspend fun update(supermarket: Supermarket) {}
    override suspend fun delete(id: String) {}
}
