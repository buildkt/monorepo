package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import java.text.DateFormat
import java.util.Date

sealed interface ProductDetailUiState {
    val snackbarHostState: SnackbarHostState

    data class Loading(override val snackbarHostState: SnackbarHostState) : ProductDetailUiState

    @Immutable
    data class Success(
        override val snackbarHostState: SnackbarHostState,
        val productId: String,
        val productName: String,
        val productHelperText: String?,
        val prices: List<PriceWithSupermarketUiState> = emptyList()
    ) : ProductDetailUiState {

        companion object {

            operator fun invoke(snackbarHostState: SnackbarHostState, product: Product, prices: List<PriceWithSupermarket>) = Success(
                snackbarHostState = snackbarHostState,
                productId = product.id,
                productName = product.name,
                productHelperText = product.helperText,
                prices = prices.map { priceWithSupermarket -> PriceWithSupermarketUiState(priceWithSupermarket) }
            )
        }
    }
    data class Failure(
        override val snackbarHostState: SnackbarHostState,
        val error: String,
    ) : ProductDetailUiState
}

data class PriceWithSupermarketUiState(
    val priceAmountCents: String,
    val priceId: String,
    val supermarketLogoUri: String,
    val supermarketName: String,
    val recordedLabel: String,
) {

    companion object {

        private val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

        operator fun invoke(priceWithSupermarket: PriceWithSupermarket) = PriceWithSupermarketUiState(
            priceAmountCents = "€%.2f".format(priceWithSupermarket.price.amountCents / 100.0),
            priceId = priceWithSupermarket.price.id,
            supermarketLogoUri = priceWithSupermarket.supermarket.logoUri,
            supermarketName = priceWithSupermarket.supermarket.name,
            recordedLabel = dateFormat.format(Date(priceWithSupermarket.price.recordedAtMillis)),
        )
    }
}
