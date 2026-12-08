package com.buildkt.pricetrack.feature.productlist

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.paging.PagingData
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Product
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Immutable
data class ProductListUiState(
    val products: Flow<PagingData<ProductUiState>> = emptyFlow<PagingData<ProductUiState>>(),
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val deletedProductSnackbar: ProductSnackbarUiState? = null,
    val errorOnRestoringDeletedProductSnackbar: ProductSnackbarUiState? = null,
)

@Immutable
data class ProductUiState(
    val id: String,
    val name: String,
    val sincePrice: String?,
    val helperText: String? = null,
    val imageUrl: String? = null,
) {

    companion object {

        operator fun invoke(product: Product) = ProductUiState(
            id = product.id,
            name = product.name,
            sincePrice = product.sincePrice?.formatCurrency(),
            helperText = product.helperText,
            imageUrl = product.imageUrl,
        )

        private fun BigDecimal.formatCurrency(locale: Locale = Locale.getDefault()): String =
            NumberFormat.getCurrencyInstance(locale).format(this)
    }
}

@Immutable
data class ProductSnackbarUiState(val productId: String, val snackbarUiState: SnackbarUiState?,)

@Immutable
data class SnackbarUiState(@StringRes val messageRes: Int, @StringRes val actionLabelRes: Int? = null,)
