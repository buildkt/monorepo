package com.buildkt.feature.product.presentation.list

import androidx.paging.PagingData
import com.buildkt.feature.product.domain.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlinx.coroutines.flow.emptyFlow

class ProductListReducerTest {

    @Test
    fun `PaneLaunched does not change state`() {
        val initial = ProductListUiState()

        val next = productListReducer.reduce(initial, ProductListIntent.PaneLaunched)

        assertEquals(initial, next)
    }

    @Test
    fun `ProductsLoaded assigns products flow`() {
        val flow = emptyFlow<PagingData<Product>>()
        val initial = ProductListUiState()

        val next = productListReducer.reduce(initial, ProductListIntent.ProductsLoaded(flow))

        assertSame(flow, next.products)
    }

    @Test
    fun `navigation intents do not change state`() {
        val initial = ProductListUiState()

        assertEquals(initial, productListReducer.reduce(initial, ProductListIntent.ProductClicked(1L)))
        assertEquals(initial, productListReducer.reduce(initial, ProductListIntent.AddProductClicked))
    }
}
