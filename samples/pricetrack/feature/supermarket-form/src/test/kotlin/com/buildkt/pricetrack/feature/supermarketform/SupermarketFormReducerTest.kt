package com.buildkt.pricetrack.feature.supermarketform

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SupermarketFormReducerTest {

    @Test
    fun `LoadSupermarket with supermarketId sets loading state and edit mode`() {
        val initialState = SupermarketFormUiState()
        val newState = SupermarketFormReducer.reduce(
            initialState,
            SupermarketFormIntent.LoadSupermarket("s123"),
        )

        assertEquals("s123", newState.editingSupermarketId)
        assertTrue(newState.isLoading)
        assertTrue(newState.isEditMode)
        assertNull(newState.error)
        assertNull(newState.isSupermarketSaved)
    }

    @Test
    fun `LoadSupermarket with null supermarketId sets loading to false`() {
        val initialState = SupermarketFormUiState()
        val newState = SupermarketFormReducer.reduce(
            initialState,
            SupermarketFormIntent.LoadSupermarket(null),
        )

        assertNull(newState.editingSupermarketId)
        assertFalse(newState.isLoading)
        assertFalse(newState.isEditMode)
    }

    @Test
    fun `LoadSupermarketResult Success updates state with details`() {
        val initialState = SupermarketFormUiState(isLoading = true)
        val intent = SupermarketFormIntent.LoadSupermarketResult.Success(
            name = "Market A",
            logoUri = "logo.jpg",
            mapsLink = "http://maps.com",
        )

        val newState = SupermarketFormReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals("Market A", newState.name)
        assertEquals("logo.jpg", newState.logoUri)
        assertEquals("http://maps.com", newState.mapsLink)
        assertNull(newState.error)
    }

    @Test
    fun `LoadSupermarketResult Failure sets error`() {
        val initialState = SupermarketFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = SupermarketFormReducer.reduce(
            initialState,
            SupermarketFormIntent.LoadSupermarketResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `Field change intents update values and clear field errors`() {
        val initialState = SupermarketFormUiState(
            nameError = NameValidationErrorType.REQUIRED,
            mapsLinkError = MapsLinkValidationErrorType.REQUIRED,
        )

        val newState1 = SupermarketFormReducer.reduce(initialState, SupermarketFormIntent.NameChanged("Super 1"))
        assertEquals("Super 1", newState1.name)
        assertNull(newState1.nameError)

        val newState2 = SupermarketFormReducer.reduce(newState1, SupermarketFormIntent.LogoUriChanged("logo.png"))
        assertEquals("logo.png", newState2.logoUri)

        val newState3 = SupermarketFormReducer.reduce(newState2, SupermarketFormIntent.MapsLinkChanged("http://maps"))
        assertEquals("http://maps", newState3.mapsLink)
        assertNull(newState3.mapsLinkError)
    }

    @Test
    fun `Validation error intents set field errors`() {
        val initialState = SupermarketFormUiState()
        val newState1 =
            SupermarketFormReducer.reduce(
                initialState,
                SupermarketFormIntent.NameValidationError(NameValidationErrorType.REQUIRED)
            )
        assertEquals(NameValidationErrorType.REQUIRED, newState1.nameError)

        val newState2 =
            SupermarketFormReducer.reduce(
                newState1,
                SupermarketFormIntent.MapsLinkValidationError(MapsLinkValidationErrorType.REQUIRED)
            )
        assertEquals(MapsLinkValidationErrorType.REQUIRED, newState2.mapsLinkError)
    }

    @Test
    fun `SaveChanges sets loading state`() {
        val initialState = SupermarketFormUiState(error = AppError.Unknown(Exception()), isSupermarketSaved = false)
        val newState = SupermarketFormReducer.reduce(initialState, SupermarketFormIntent.SaveChanges)

        assertTrue(newState.isLoading)
        assertNull(newState.error)
        assertNull(newState.isSupermarketSaved)
    }

    @Test
    fun `SaveChangesResult Success updates state`() {
        val initialState = SupermarketFormUiState(isLoading = true)
        val newState = SupermarketFormReducer.reduce(
            initialState,
            SupermarketFormIntent.SaveChangesResult.Success,
        )

        assertFalse(newState.isLoading)
        assertEquals(true, newState.isSupermarketSaved)
    }

    @Test
    fun `SaveChangesResult Failure sets error`() {
        val initialState = SupermarketFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = SupermarketFormReducer.reduce(
            initialState,
            SupermarketFormIntent.SaveChangesResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isSupermarketSaved)
        assertEquals(error, newState.error)
    }

    @Test
    fun `SaveChangesResult FieldsValidationError sets isSupermarketSaved to false`() {
        val initialState = SupermarketFormUiState(isLoading = true)
        val newState = SupermarketFormReducer.reduce(
            initialState,
            SupermarketFormIntent.SaveChangesResult.FieldsValidationError,
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isSupermarketSaved)
    }

    @Test
    fun `NavigateBack keeps state unchanged`() {
        val initialState = SupermarketFormUiState()
        val newState = SupermarketFormReducer.reduce(initialState, SupermarketFormIntent.NavigateBack)

        assertEquals(initialState, newState)
    }
}
