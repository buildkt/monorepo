package com.buildkt.pricetrack.feature.productlist

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.Product

@Immutable
data class ProductListUiState(
    val products: List<ProductUiState> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val snackbarHostState: SnackbarHostState = SnackbarHostState(),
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
