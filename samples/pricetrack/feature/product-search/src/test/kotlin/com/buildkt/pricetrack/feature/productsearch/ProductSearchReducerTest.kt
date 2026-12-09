package com.buildkt.pricetrack.feature.productsearch

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals

class ProductSearchReducerTest {

    @Test
    fun `UpdateQuery records the query`() {
        val newState = ProductSearchReducer.reduce(ProductSearchUiState(), ProductSearchIntent.UpdateQuery("milk"))

        assertEquals(ProductSearchUiState(query = "milk"), newState)
    }

    @Test
    fun `UpdateSelectedBrand records the brand`() {
        val initialState = ProductSearchUiState(selectedBrand = "BrandX")

        assertEquals(
            ProductSearchUiState(selectedBrand = "BrandY"),
            ProductSearchReducer.reduce(initialState, ProductSearchIntent.UpdateSelectedBrand("BrandY")),
        )
        assertEquals(
            ProductSearchUiState(selectedBrand = null),
            ProductSearchReducer.reduce(initialState, ProductSearchIntent.UpdateSelectedBrand(null)),
        )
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
        assertEquals(initialState, ProductSearchReducer.reduce(initialState, ProductSearchIntent.ProductSelected("p1")))
        assertEquals(initialState, ProductSearchReducer.reduce(initialState, ProductSearchIntent.NavigateBack))
    }
}
