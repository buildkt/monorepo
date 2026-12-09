package com.buildkt.pricetrack.feature.productform

import com.buildkt.pricetrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProductFormReducerTest {

    @Test
    fun `HelperTextChanged updates helperText`() {
        val initialState = ProductFormUiState(helperText = "")
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.HelperTextChanged("1kg"),
        )

        assertEquals("1kg", newState.helperText)
    }

    @Test
    fun `HelperTextChangeValidationError keeps state unchanged`() {
        val initialState = ProductFormUiState()
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.HelperTextChangeValidationError("error"),
        )

        assertEquals(initialState, newState)
    }

    @Test
    fun `ImageChanged updates imageUrl and resets selection and loading`() {
        val initialState = ProductFormUiState(
            selectedImageBytes = byteArrayOf(1, 2, 3),
            selectedImageContentType = "image/png",
            isImageLoading = true,
        )
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.ImageChanged("http://example.com/img.png"),
        )

        assertEquals("http://example.com/img.png", newState.imageUrl)
        assertNull(newState.selectedImageBytes)
        assertNull(newState.selectedImageContentType)
        assertFalse(newState.isImageLoading)
    }

    @Test
    fun `ImageProcessingStarted sets isImageLoading to true`() {
        val initialState = ProductFormUiState(isImageLoading = false)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.ImageProcessingStarted,
        )

        assertTrue(newState.isImageLoading)
    }

    @Test
    fun `ImageSelected updates bytes and contentType and clears loading`() {
        val bytes = byteArrayOf(1, 2)
        val initialState = ProductFormUiState(isImageLoading = true)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.ImageSelected(bytes, "image/jpeg"),
        )

        assertEquals(bytes, newState.selectedImageBytes)
        assertEquals("image/jpeg", newState.selectedImageContentType)
        assertFalse(newState.isImageLoading)
    }

    @Test
    fun `CameraCaptureReady stores the pending capture uri`() {
        val newState = ProductFormReducer.reduce(
            ProductFormUiState(),
            ProductFormIntent.CameraCaptureReady("content://app.fileprovider/my_images/p.jpg"),
        )

        assertEquals("content://app.fileprovider/my_images/p.jpg", newState.pendingCameraCaptureUri)
    }

    @Test
    fun `CameraCaptureLaunched clears the pending capture uri`() {
        val newState = ProductFormReducer.reduce(
            ProductFormUiState(pendingCameraCaptureUri = "content://app.fileprovider/my_images/p.jpg"),
            ProductFormIntent.CameraCaptureLaunched,
        )

        assertNull(newState.pendingCameraCaptureUri)
    }

    @Test
    fun `LoadProduct with productId sets loading and edit mode`() {
        val initialState = ProductFormUiState()
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.LoadProduct("p123"),
        )

        assertEquals("p123", newState.editingProductId)
        assertTrue(newState.isLoading)
        assertTrue(newState.isEditMode)
        assertNull(newState.isProductFound)
        assertNull(newState.error)
    }

    @Test
    fun `LoadProduct with null productId sets loading to false`() {
        val initialState = ProductFormUiState()
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.LoadProduct(null),
        )

        assertNull(newState.editingProductId)
        assertFalse(newState.isLoading)
        assertFalse(newState.isEditMode)
    }

    @Test
    fun `LoadProductResult Success populates product details`() {
        val initialState = ProductFormUiState(isLoading = true)
        val intent = ProductFormIntent.LoadProductResult.Success(
            name = "Coffee",
            helperText = "500g",
            brand = "BrandX",
            barcode = "123456",
            imageUrl = "coffee.jpg",
        )

        val newState = ProductFormReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(true, newState.isProductFound)
        assertEquals("Coffee", newState.name)
        assertEquals("500g", newState.helperText)
        assertEquals("BrandX", newState.brand)
        assertEquals("123456", newState.barcode)
        assertEquals("coffee.jpg", newState.imageUrl)
        assertNull(newState.error)
    }

    @Test
    fun `LoadProductResult Failure updates error`() {
        val initialState = ProductFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.LoadProductResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(error, newState.error)
    }

    @Test
    fun `LoadProductResult ProductNotFoundError sets isProductFound to false`() {
        val initialState = ProductFormUiState(isLoading = true)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.LoadProductResult.ProductNotFoundError,
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isProductFound)
    }

    @Test
    fun `NameChanged updates name and clears nameError`() {
        val initialState =
            ProductFormUiState(name = "Old", nameError = NameValidationErrorType.NAME_OR_HELPER_TEXT_REQUIRED)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.NameChanged("New Name"),
        )

        assertEquals("New Name", newState.name)
        assertNull(newState.nameError)
    }

    @Test
    fun `NameChangeValidationError sets nameError`() {
        val initialState = ProductFormUiState()
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.NameChangeValidationError(NameValidationErrorType.NAME_OR_HELPER_TEXT_REQUIRED),
        )

        assertEquals(NameValidationErrorType.NAME_OR_HELPER_TEXT_REQUIRED, newState.nameError)
    }

    @Test
    fun `SaveChanges sets loading state`() {
        val initialState = ProductFormUiState(error = AppError.Unknown(Exception()), isProductSaved = false)
        val newState = ProductFormReducer.reduce(initialState, ProductFormIntent.SaveChanges)

        assertTrue(newState.isLoading)
        assertNull(newState.isProductSaved)
        assertNull(newState.error)
    }

    @Test
    fun `SaveChangesResult Success updates state`() {
        val initialState = ProductFormUiState(isLoading = true)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.SaveChangesResult.Success,
        )

        assertFalse(newState.isLoading)
        assertEquals(true, newState.isProductSaved)
    }

    @Test
    fun `SaveChangesResult Failure sets error`() {
        val initialState = ProductFormUiState(isLoading = true)
        val error = AppError.Unknown(Exception())
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.SaveChangesResult.Failure(error),
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isProductSaved)
        assertEquals(error, newState.error)
    }

    @Test
    fun `SaveChangesResult FieldsValidationError sets isProductSaved to false`() {
        val initialState = ProductFormUiState(isLoading = true)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.SaveChangesResult.FieldsValidationError,
        )

        assertFalse(newState.isLoading)
        assertEquals(false, newState.isProductSaved)
    }

    @Test
    fun `ScanBarcodeClicked sets isScanning to true`() {
        val initialState = ProductFormUiState(isScanning = false)
        val newState = ProductFormReducer.reduce(initialState, ProductFormIntent.ScanBarcodeClicked)

        assertTrue(newState.isScanning)
    }

    @Test
    fun `BarcodeScanned updates barcode, scannedBarcode, loading, and stops scanning`() {
        val initialState = ProductFormUiState(isScanning = true)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.BarcodeScanned("987654321"),
        )

        assertFalse(newState.isScanning)
        assertEquals("987654321", newState.scannedBarcode)
        assertEquals("987654321", newState.barcode)
        assertTrue(newState.isLoading)
    }

    @Test
    fun `ScanningDismissed sets isScanning to false`() {
        val initialState = ProductFormUiState(isScanning = true)
        val newState = ProductFormReducer.reduce(initialState, ProductFormIntent.ScanningDismissed)

        assertFalse(newState.isScanning)
    }

    @Test
    fun `BarcodeChanged and BrandChanged update respective fields`() {
        val initialState = ProductFormUiState()
        val newState1 = ProductFormReducer.reduce(initialState, ProductFormIntent.BarcodeChanged("111"))
        val newState2 = ProductFormReducer.reduce(newState1, ProductFormIntent.BrandChanged("BrandY"))

        assertEquals("111", newState2.barcode)
        assertEquals("BrandY", newState2.brand)
    }

    @Test
    fun `BarcodeLookupResult Success updates fields if non-null`() {
        val initialState = ProductFormUiState(name = "Existing", brand = "OldBrand", isLoading = true)
        val intent = ProductFormIntent.BarcodeLookupResult.Success(
            barcode = "999",
            name = "NewName",
            brand = null, // Should keep OldBrand
            imageUrl = "new.jpg",
        )

        val newState = ProductFormReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals("999", newState.barcode)
        assertEquals("NewName", newState.name)
        assertEquals("OldBrand", newState.brand)
        assertEquals("new.jpg", newState.imageUrl)
    }

    @Test
    fun `BarcodeLookupResult Failure stops loading`() {
        val initialState = ProductFormUiState(isLoading = true)
        val newState = ProductFormReducer.reduce(
            initialState,
            ProductFormIntent.BarcodeLookupResult.Failure,
        )

        assertFalse(newState.isLoading)
    }

    @Test
    fun `NavigateBack keeps state unchanged`() {
        val initialState = ProductFormUiState()
        val newState = ProductFormReducer.reduce(initialState, ProductFormIntent.NavigateBack)

        assertEquals(initialState, newState)
    }
}
