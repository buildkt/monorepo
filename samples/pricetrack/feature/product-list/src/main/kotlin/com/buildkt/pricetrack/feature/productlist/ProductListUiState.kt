package com.buildkt.pricetrack.feature.productlist

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.Product

@Immutable
data class ProductListUiState(
    val products: List<ProductUiState> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val deletedProductSnackbar: ProductSnackbarUiState? = null,
    val errorOnRestoringDeletedProductSnackbar: ProductSnackbarUiState? = null,
)

@Immutable
data class ProductUiState(
    val id: String,
    val name: String,
    val helperText: String? = null,
) {

    companion object {

        operator fun invoke(product: Product) = ProductUiState(
            id = product.id,
            name = product.name,
            helperText = product.helperText
        )
    }
}

@Immutable
data class ProductSnackbarUiState(
    val productId: String,
    val snackbarUiState: SnackbarUiState?,
)

@Immutable
data class SnackbarUiState(
    val message: String,
    val actionLabel: String? = null,
)
