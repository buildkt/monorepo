package com.buildkt.pricetrack.feature.productsearch

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.Product
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Immutable
data class ProductSearchUiState(
    val query: String = "",
    val selectedBrand: String? = null,
    val availableBrands: List<String> = emptyList(),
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
