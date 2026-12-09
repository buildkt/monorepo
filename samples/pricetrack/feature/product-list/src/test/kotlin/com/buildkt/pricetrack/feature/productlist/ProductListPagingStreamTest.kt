package com.buildkt.pricetrack.feature.productlist

import androidx.paging.testing.asSnapshot
import com.buildkt.pricetrack.domain.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class ProductListPagingStreamTest {

    @Test
    fun `streams the repository's products as product UI states`() = runTest {
        val products = listOf(
            Product(id = "p1", name = "Milk", helperText = "Whole"),
            Product(id = "p2", name = "Bread", helperText = null),
        )
        val stream = ProductListPagingStream(FakeProductRepository(products = products))

        // Snapshot the first page set on its own: the flow cachedIn shares never completes, so asSnapshot would wait
        val page = stream.open(MutableStateFlow(ProductListUiState()), backgroundScope).first()
        val items = flowOf(page).asSnapshot()

        assertEquals(products.map { ProductUiState(it) }, items)
    }
}
