package com.buildkt.pricetrack.feature.productlist

import androidx.paging.PagingData
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Product
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf

class ProductListReducerTest {

    private val deletedSnackbar = SnackbarUiState(
        messageRes = R.string.pricetrack_product_list_product_deleted_snackbar_message,
        actionLabelRes = R.string.pricetrack_product_list_product_deleted_snackbar_undo_action,
    )

    private val restoreErrorSnackbar = SnackbarUiState(
        messageRes = R.string.pricetrack_product_list_restore_product_error_snackbar_message,
        actionLabelRes = R.string.pricetrack_product_list_restore_product_error_snackbar_retry_action,
    )

    @Test
    fun `LoadProductList sets loading state and clears error`() {
        val initialState = ProductListUiState(error = AppError.Unknown(Exception()))
        val newState = ProductListReducer.reduce(initialState, ProductListIntent.LoadProductList)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `RefreshProductList sets loading state and clears error`() {
        val initialState = ProductListUiState(error = AppError.Unknown(Exception()))
        val newState = ProductListReducer.reduce(initialState, ProductListIntent.RefreshProductList)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `LoadProductListResult Success updates state with products`() {
        val initialState = ProductListUiState(isLoading = true)
        val flow = flowOf(PagingData.from(listOf(Product(id = "p1", name = "Test", helperText = null))))
        val intent = ProductListIntent.LoadProductListResult.Success(flow)

        val newState = ProductListReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertNotNull(newState.products)
        assertNull(newState.error)
    }

    @Test
    fun `LoadProductListResult Failure updates error`() {
        val initialState = ProductListUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val intent = ProductListIntent.LoadProductListResult.Failure(error)

        val newState = ProductListReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `PromptForRestoreDeletedProduct sets deletedProductSnackbar`() {
        val initialState = ProductListUiState()
        val newState = ProductListReducer.reduce(
            initialState,
            ProductListIntent.PromptForRestoreDeletedProduct("p123")
        )

        val snackbar = newState.deletedProductSnackbar
        assertNotNull(snackbar)
        assertEquals("p123", snackbar.productId)
        assertEquals(deletedSnackbar, snackbar.snackbarUiState)
    }

    @Test
    fun `RestoreDeletedProductAccepted clears snackbarUiState`() {
        val initialState = ProductListUiState(
            deletedProductSnackbar = ProductSnackbarUiState("p123", deletedSnackbar),
            errorOnRestoringDeletedProductSnackbar = ProductSnackbarUiState("p123", restoreErrorSnackbar)
        )
        val newState = ProductListReducer.reduce(
            initialState,
            ProductListIntent.RestoreDeletedProductAccepted("p123")
        )

        assertNull(newState.deletedProductSnackbar?.snackbarUiState)
        assertNull(newState.errorOnRestoringDeletedProductSnackbar?.snackbarUiState)
    }

    @Test
    fun `RestoreDeletedProductRejected clears snackbars`() {
        val initialState = ProductListUiState(
            deletedProductSnackbar = ProductSnackbarUiState("p123", deletedSnackbar),
            errorOnRestoringDeletedProductSnackbar = ProductSnackbarUiState("p123", restoreErrorSnackbar)
        )
        val newState = ProductListReducer.reduce(
            initialState,
            ProductListIntent.RestoreDeletedProductRejected
        )

        assertNull(newState.deletedProductSnackbar)
        assertNull(newState.errorOnRestoringDeletedProductSnackbar)
    }

    @Test
    fun `RestoreDeletedProductResult Success clears deletedProductSnackbar`() {
        val initialState = ProductListUiState(
            deletedProductSnackbar = ProductSnackbarUiState("p123", deletedSnackbar)
        )
        val product = Product("p123", "Restored", null)
        val newState = ProductListReducer.reduce(
            initialState,
            ProductListIntent.RestoreDeletedProductResult.Success(product)
        )

        assertNull(newState.deletedProductSnackbar)
    }

    @Test
    fun `RestoreDeletedProductResult Failure sets errorOnRestoringDeletedProductSnackbar`() {
        val initialState = ProductListUiState(
            deletedProductSnackbar = ProductSnackbarUiState("p123", deletedSnackbar)
        )
        val error = AppError.Unknown(Exception())
        val newState = ProductListReducer.reduce(
            initialState,
            ProductListIntent.RestoreDeletedProductResult.Failure("p123", error)
        )

        assertNull(newState.deletedProductSnackbar)
        val errSnackbar = newState.errorOnRestoringDeletedProductSnackbar
        assertNotNull(errSnackbar)
        assertEquals("p123", errSnackbar.productId)
        assertEquals(restoreErrorSnackbar, errSnackbar.snackbarUiState)
    }

    @Test
    fun `Other intents keep state unchanged`() {
        val initialState = ProductListUiState()
        assertEquals(initialState, ProductListReducer.reduce(initialState, ProductListIntent.AddNewProduct))
        assertEquals(initialState, ProductListReducer.reduce(initialState, ProductListIntent.NavigateToSearch))
        assertEquals(initialState, ProductListReducer.reduce(initialState, ProductListIntent.NavigateToSupermarketList))
        assertEquals(initialState, ProductListReducer.reduce(initialState, ProductListIntent.ProductSelected("p1")))
    }
}
