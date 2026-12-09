package com.buildkt.pricetrack.feature.productform

import com.buildkt.pricetrack.domain.AppError

sealed interface ProductFormIntent {

    data class HelperTextChanged(val value: String) : ProductFormIntent

    data class HelperTextChangeValidationError(val error: String?) : ProductFormIntent

    data class ImageChanged(val value: String?) : ProductFormIntent

    data class ImageUriPicked(val uriString: String) : ProductFormIntent

    data object ImageProcessingStarted : ProductFormIntent

    /** The user chose to take a photo: SideEffects create the capture file and its content URI. */
    data object TakePhotoClicked : ProductFormIntent

    data class CameraCaptureReady(val uriString: String) : ProductFormIntent

    data object CameraCaptureLaunched : ProductFormIntent

    data class ImageSelected(val bytes: ByteArray, val contentType: String) : ProductFormIntent

    data class LoadProduct(val productId: String?) : ProductFormIntent

    sealed interface LoadProductResult : ProductFormIntent {

        data class Success(
            val name: String,
            val helperText: String,
            val barcode: String? = null,
            val brand: String? = null,
            val imageUrl: String?
        ) : LoadProductResult

        data class Failure(val error: AppError) : LoadProductResult

        data object ProductNotFoundError : LoadProductResult
    }

    data class NameChanged(val value: String) : ProductFormIntent

    data class NameChangeValidationError(val error: NameValidationErrorType?) : ProductFormIntent

    data object NavigateBack : ProductFormIntent

    data object SaveChanges : ProductFormIntent

    sealed interface SaveChangesResult : ProductFormIntent {

        data object Success : SaveChangesResult

        data class Failure(val error: AppError) : SaveChangesResult

        data object FieldsValidationError : SaveChangesResult
    }

    data object ScanBarcodeClicked : ProductFormIntent

    data class BarcodeScanned(val value: String) : ProductFormIntent

    data object ScanningDismissed : ProductFormIntent

    data class BarcodeChanged(val value: String) : ProductFormIntent

    data class BrandChanged(val value: String) : ProductFormIntent

    sealed interface BarcodeLookupResult : ProductFormIntent {

        data class Success(val barcode: String, val name: String?, val brand: String?, val imageUrl: String?) :
            BarcodeLookupResult

        data object Failure : BarcodeLookupResult
    }
}
