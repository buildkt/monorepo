package com.buildkt.pricetrack.feature.productsearch

import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

class ProductSearchPagingStreamTest {

    private val milk = Product(id = "p1", name = "Milk", helperText = null)

    @Test
    fun `searches the query and brand once they stop changing`() = runTest {
        val repository = FakeProductRepository(products = listOf(milk))
        val state = MutableStateFlow(ProductSearchUiState())
        val pages = collect(ProductSearchPagingStream(repository), state)

        state.value = ProductSearchUiState(query = "mi")
        runCurrent()
        advanceTimeBy(SEARCH_DEBOUNCE / 2)
        state.value = ProductSearchUiState(query = "milk", selectedBrand = "BrandA")
        runCurrent()

        assertNull(repository.lastQuery, "Searched before the query settled")

        advanceTimeBy(SEARCH_DEBOUNCE)
        runCurrent()

        assertEquals("milk", repository.lastQuery)
        assertEquals("BrandA", repository.lastBrand)
        assertEquals(listOf(ProductUiState(milk)), flowOf(pages.last()).asSnapshot())
    }

    @Test
    fun `without a query or brand, the results are empty and nothing is searched`() = runTest {
        val repository = FakeProductRepository(products = listOf(milk))
        val pages = collect(ProductSearchPagingStream(repository), MutableStateFlow(ProductSearchUiState(query = " ")))

        advanceTimeBy(SEARCH_DEBOUNCE * 2)
        runCurrent()

        assertNull(repository.lastQuery)
        assertTrue(flowOf(pages.last()).asSnapshot().isEmpty())
    }

    @Test
    fun `a failed search is an empty page, not a crash`() = runTest {
        val error = AppErrorException(AppError.Unknown(Exception("Search failed")))
        val repository = FakeProductRepository(searchError = error)
        val pages =
            collect(ProductSearchPagingStream(repository), MutableStateFlow(ProductSearchUiState(query = "milk")))

        advanceTimeBy(SEARCH_DEBOUNCE * 2)
        runCurrent()

        assertTrue(flowOf(pages.last()).asSnapshot().isEmpty())
    }

    /** Every page set the stream emits, collected in the background for the rest of the test. */
    private fun TestScope.collect(
        stream: ProductSearchPagingStream,
        state: MutableStateFlow<ProductSearchUiState>,
    ): List<PagingData<ProductUiState>> {
        val pages = mutableListOf<PagingData<ProductUiState>>()
        backgroundScope.launch { stream.open(state, backgroundScope).collect { pages += it } }
        runCurrent()
        return pages
    }
}
