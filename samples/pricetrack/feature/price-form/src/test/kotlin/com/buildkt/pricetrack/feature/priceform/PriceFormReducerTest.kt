package com.buildkt.pricetrack.feature.priceform

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PriceFormReducerTest {

    @Test
    fun `LoadPriceForm sets loading state and initial params`() {
        val initialState = PriceFormUiState()
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.LoadPriceForm(productId = "prod1", priceId = "price1"),
        )

        assertEquals("prod1", newState.productId)
        assertEquals("price1", newState.editingPriceId)
        assertTrue(newState.isLoading)
        assertTrue(newState.isEditMode)
        assertNull(newState.error)
        assertNull(newState.isPriceSaved)
    }

    @Test
    fun `LoadPriceForm with null priceId sets isEditMode to false`() {
        val initialState = PriceFormUiState()
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.LoadPriceForm(productId = "prod1", priceId = null),
        )

        assertFalse(newState.isEditMode)
    }

    @Test
    fun `LoadPriceFormResult Success updates state with values`() {
        val initialState = PriceFormUiState(isLoading = true, amountInput = "")
        val supermarket = SupermarketOption(id = "sm1", name = "Supermarket 1", logoUri = "logo.png")
        val intent = PriceFormIntent.LoadPriceFormResult.Success(
            supermarkets = listOf(supermarket),
            selectedSupermarket = supermarket,
            amountInput = "10.99",
            recordedAtLabel = "Today",
            isEditMode = true,
        )

        val newState = PriceFormReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(listOf(supermarket), newState.supermarkets)
        assertEquals(supermarket, newState.selectedSupermarket)
        assertEquals("10.99", newState.amountInput)
        assertEquals("Today", newState.recordedAtLabel)
        assertTrue(newState.isEditMode)
        assertNull(newState.error)
    }

    @Test
    fun `LoadPriceFormResult Success retains existing non-blank amountInput`() {
        val initialState = PriceFormUiState(amountInput = "15.00")
        val supermarket = SupermarketOption(id = "sm1", name = "Supermarket 1")
        val intent = PriceFormIntent.LoadPriceFormResult.Success(
            supermarkets = listOf(supermarket),
            selectedSupermarket = supermarket,
            amountInput = "10.99",
            recordedAtLabel = null,
            isEditMode = false,
        )

        val newState = PriceFormReducer.reduce(initialState, intent)

        assertEquals("15.00", newState.amountInput)
    }

    @Test
    fun `LoadPriceFormResult Failure updates error and clears loading`() {
        val initialState = PriceFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception("Error"))
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.LoadPriceFormResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `HandleSavedState SupermarketSelected adds supermarket if missing and updates selected`() {
        val initialState = PriceFormUiState(
            supermarkets = listOf(SupermarketOption("sm1", "Super 1")),
        )
        val savedState = PriceFormSavedState.SupermarketSelected(
            supermarketId = "sm2",
            supermarketName = "Super 2",
            supermarketLogoUri = "logo2.png",
        )

        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.HandleSavedState(savedState),
        )

        assertEquals(2, newState.supermarkets.size)
        assertEquals(SupermarketOption("sm2", "Super 2", "logo2.png"), newState.selectedSupermarket)
    }

    @Test
    fun `AmountChanged updates amountInput and clears amountError`() {
        val initialState = PriceFormUiState(amountInput = "0", amountError = AmountValidationErrorType.INVALID_FORMAT)
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.AmountChanged("12.50"),
        )

        assertEquals("12.50", newState.amountInput)
        assertNull(newState.amountError)
    }

    @Test
    fun `AmountValidationError updates amountError`() {
        val initialState = PriceFormUiState()
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.AmountValidationError(AmountValidationErrorType.REQUIRED),
        )

        assertEquals(AmountValidationErrorType.REQUIRED, newState.amountError)
    }

    @Test
    fun `SaveChanges sets loading state`() {
        val initialState = PriceFormUiState(error = AppError.Unknown(Exception()), isPriceSaved = false)
        val newState = PriceFormReducer.reduce(initialState, PriceFormIntent.SaveChanges)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
        assertNull(newState.isPriceSaved)
    }

    @Test
    fun `SaveChangesResult Success updates state`() {
        val initialState = PriceFormUiState(isLoading = true)
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.SaveChangesResult.Success,
        )

        assertFalse(newState.isLoading)
        assertEquals(true, newState.isPriceSaved)
    }

    @Test
    fun `SaveChangesResult Failure updates state with error`() {
        val initialState = PriceFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.SaveChangesResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isPriceSaved)
        assertEquals(error, newState.error)
    }

    @Test
    fun `SaveChangesResult FieldsValidationError sets isPriceSaved to false`() {
        val initialState = PriceFormUiState(isLoading = true)
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.SaveChangesResult.FieldsValidationError,
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isPriceSaved)
    }

    @Test
    fun `DeletePrice sets loading state`() {
        val initialState = PriceFormUiState(error = AppError.Unknown(Exception()))
        val newState = PriceFormReducer.reduce(initialState, PriceFormIntent.DeletePrice)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
    }

    @Test
    fun `DeletePriceResult Success clears loading`() {
        val initialState = PriceFormUiState(isLoading = true)
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.DeletePriceResult.Success,
        )

        assertFalse(newState.isLoading)
    }

    @Test
    fun `DeletePriceResult Failure sets error`() {
        val initialState = PriceFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = PriceFormReducer.reduce(
            initialState,
            PriceFormIntent.DeletePriceResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `NavigateBack keeps state unchanged`() {
        val initialState = PriceFormUiState()
        val newState = PriceFormReducer.reduce(initialState, PriceFormIntent.NavigateBack)

        assertEquals(initialState, newState)
    }
}
