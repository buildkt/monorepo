package com.buildkt.pricetrack.feature.productsearch

import androidx.paging.PagingData
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Product
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProductSearchReducerTest {

    @Test
    fun `UpdateQuery updates query and sets isLoading to true when non-blank`() {
        val initialState = ProductSearchUiState(query = "")
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.UpdateQuery("milk")
        )

        assertEquals("milk", newState.query)
        assertTrue(newState.isLoading)
    }

    @Test
    fun `UpdateQuery with blank query sets isLoading to false if selectedBrand is null`() {
        val initialState = ProductSearchUiState(query = "milk", isLoading = true, selectedBrand = null)
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.UpdateQuery("")
        )

        assertEquals("", newState.query)
        assertFalse(newState.isLoading)
    }

    @Test
    fun `UpdateSelectedBrand updates brand and calculates isLoading`() {
        val initialState = ProductSearchUiState(selectedBrand = null, query = "")
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.UpdateSelectedBrand("BrandX")
        )

        assertEquals("BrandX", newState.selectedBrand)
        assertTrue(newState.isLoading)
    }

    @Test
    fun `ClearSearch resets query, selectedBrand and isLoading`() {
        val initialState = ProductSearchUiState(query = "milk", selectedBrand = "BrandX", isLoading = true)
        val newState = ProductSearchReducer.reduce(initialState, ProductSearchIntent.ClearSearch)

        assertEquals("", newState.query)
        assertNull(newState.selectedBrand)
        assertFalse(newState.isLoading)
    }

    @Test
    fun `SearchResult Success updates results and stops loading`() {
        val initialState = ProductSearchUiState(isLoading = true)
        val flow = flowOf(PagingData.from(listOf(Product(id = "p1", name = "Milk", helperText = null))))
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.SearchResult.Success(flow)
        )

        assertFalse(newState.isLoading)
        assertNotNull(newState.results)
        assertNull(newState.error)
    }

    @Test
    fun `SearchResult Failure sets error and stops loading`() {
        val initialState = ProductSearchUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.SearchResult.Failure(error)
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `LoadBrandsResult Success updates availableBrands`() {
        val initialState = ProductSearchUiState()
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.LoadBrandsResult.Success(listOf("BrandA", "BrandB"))
        )

        assertEquals(listOf("BrandA", "BrandB"), newState.availableBrands)
    }

    @Test
    fun `LoadBrandsResult Failure keeps state unchanged`() {
        val initialState = ProductSearchUiState()
        val newState = ProductSearchReducer.reduce(
            initialState,
            ProductSearchIntent.LoadBrandsResult.Failure(AppError.Unknown(Exception()))
        )

        assertEquals(initialState, newState)
    }

    @Test
    fun `Other intents keep state unchanged`() {
        val initialState = ProductSearchUiState()
        assertEquals(initialState, ProductSearchReducer.reduce(initialState, ProductSearchIntent.LoadBrands))
        assertEquals(initialState, ProductSearchReducer.reduce(initialState, ProductSearchIntent.TriggerSearch))
        assertEquals(initialState, ProductSearchReducer.reduce(initialState, ProductSearchIntent.ProductSelected("p1")))
        assertEquals(initialState, ProductSearchReducer.reduce(initialState, ProductSearchIntent.NavigateBack))
    }
}
