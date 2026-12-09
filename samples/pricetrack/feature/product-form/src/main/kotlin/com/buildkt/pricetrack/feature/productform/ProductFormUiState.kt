package com.buildkt.pricetrack.feature.productform

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class ProductFormUiState(
    val helperText: String = "",

    val name: String = "",
    val nameError: NameValidationErrorType? = null,

    val brand: String = "",
    val barcode: String? = null,

    val editingProductId: String? = null,
    val isEditMode: Boolean = false,

    val imageUrl: String? = null,
    val selectedImageBytes: ByteArray? = null,
    val selectedImageContentType: String? = null,
    val isImageLoading: Boolean = false,
    /** Content URI of a camera capture file, waiting for the Pane to launch the camera with it. */
    val pendingCameraCaptureUri: String? = null,

    val isLoading: Boolean = false,
    val isProductFound: Boolean? = null,

    val isProductSaved: Boolean? = null,
    val error: AppError? = null,

    val isScanning: Boolean = false,
    val scannedBarcode: String? = null,
) {
    val isFormValid: Boolean
        get() = nameError == null && (helperText.isNotBlank() || name.isNotBlank())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProductFormUiState

        if (helperText != other.helperText) return false
        if (name != other.name) return false
        if (nameError != other.nameError) return false
        if (editingProductId != other.editingProductId) return false
        if (brand != other.brand) return false
        if (barcode != other.barcode) return false
        if (isEditMode != other.isEditMode) return false
        if (imageUrl != other.imageUrl) return false
        if (selectedImageBytes != null) {
            if (other.selectedImageBytes == null) return false
            if (!selectedImageBytes.contentEquals(other.selectedImageBytes)) return false
        } else if (other.selectedImageBytes != null) {
            return false
        }
        if (selectedImageContentType != other.selectedImageContentType) return false
        if (isImageLoading != other.isImageLoading) return false
        if (pendingCameraCaptureUri != other.pendingCameraCaptureUri) return false
        if (isLoading != other.isLoading) return false
        if (isProductFound != other.isProductFound) return false
        if (isProductSaved != other.isProductSaved) return false
        if (isScanning != other.isScanning) return false
        if (scannedBarcode != other.scannedBarcode) return false
        if (error != other.error) return false

        return true
    }

    override fun hashCode(): Int {
        var result = helperText.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + (nameError?.hashCode() ?: 0)
        result = 31 * result + (editingProductId?.hashCode() ?: 0)
        result = 31 * result + brand.hashCode()
        result = 31 * result + (barcode?.hashCode() ?: 0)
        result = 31 * result + isEditMode.hashCode()
        result = 31 * result + (imageUrl?.hashCode() ?: 0)
        result = 31 * result + (selectedImageBytes?.contentHashCode() ?: 0)
        result = 31 * result + (selectedImageContentType?.hashCode() ?: 0)
        result = 31 * result + isImageLoading.hashCode()
        result = 31 * result + (pendingCameraCaptureUri?.hashCode() ?: 0)
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + (isProductFound?.hashCode() ?: 0)
        result = 31 * result + (isProductSaved?.hashCode() ?: 0)
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + (isScanning.hashCode())
        result = 31 * result + (scannedBarcode?.hashCode() ?: 0)
        return result
    }
}

enum class NameValidationErrorType {
    /** Neither the name nor the helper text was filled in. */
    NAME_OR_HELPER_TEXT_REQUIRED,
}
