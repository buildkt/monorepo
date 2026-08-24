package com.buildkt.pricetrack.feature.productform

import com.buildkt.mvi.Reducer

val ProductFormReducer: Reducer<ProductFormUiState, ProductFormIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductFormIntent.HelperTextChanged -> state.copy(
            helperText = intent.value,
        )

        is ProductFormIntent.HelperTextChangeValidationError -> state

        is ProductFormIntent.ImageChanged -> state.copy(
            imageUrl = intent.value,
            selectedImageBytes = null,
            selectedImageContentType = null,
            isImageLoading = false,
        )

        is ProductFormIntent.ImageProcessingStarted -> state.copy(
            isImageLoading = true,
        )

        is ProductFormIntent.ImageSelected -> state.copy(
            selectedImageBytes = intent.bytes,
            selectedImageContentType = intent.contentType,
            isImageLoading = false,
        )

        is ProductFormIntent.LoadProduct -> state.copy(
            editingProductId = intent.productId,
            isLoading = intent.productId != null,
            isEditMode = intent.productId != null,
            isProductFound = null,
            error = null,
        )

        is ProductFormIntent.LoadProductResult.Success -> state.copy(
            helperText = intent.helperText,
            name = intent.name,
            imageUrl = intent.imageUrl,
            isLoading = false,
            isProductFound = true,
            error = null,
        )

        is ProductFormIntent.LoadProductResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        is ProductFormIntent.LoadProductResult.ProductNotFoundError -> state.copy(
            isLoading = false,
            isProductFound = false,
        )

        is ProductFormIntent.NameChanged -> state.copy(
            name = intent.value,
            nameError = null,
        )

        is ProductFormIntent.NameChangeValidationError -> state.copy(
            nameError = intent.error
        )

        is ProductFormIntent.NavigateBack -> state

        is ProductFormIntent.SaveChanges -> state.copy(
            isLoading = true,
            isProductSaved = null,
            error = null,
        )

        is ProductFormIntent.SaveChangesResult.Success -> state.copy(
            isLoading = false,
            isProductSaved = true,
        )

        is ProductFormIntent.SaveChangesResult.Failure -> state.copy(
            isLoading = false,
            isProductSaved = false,
            error = intent.error,
        )

        is ProductFormIntent.SaveChangesResult.FieldsValidationError -> state.copy(
            isLoading = false,
            isProductSaved = false,
        )
    }
}
