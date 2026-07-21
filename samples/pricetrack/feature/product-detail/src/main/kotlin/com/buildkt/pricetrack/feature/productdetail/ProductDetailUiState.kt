package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.ProductPrice
import com.buildkt.pricetrack.domain.Supermarket
import java.text.DateFormat
import java.util.Date

sealed interface ProductDetailUiState {

    data object Loading : ProductDetailUiState

    @Immutable
    data class Success(
        val productId: String,
        val productName: String,
        val productHelperText: String?,
        val prices: List<PriceWithSupermarketUiState> = emptyList()
    ) : ProductDetailUiState {

        companion object {

            operator fun invoke(product: Product, prices: List<PriceWithSupermarket>) = Success(
                productId = product.id,
                productName = product.name,
                productHelperText = product.helperText,
                prices = prices.map { priceWithSupermarket -> PriceWithSupermarketUiState(priceWithSupermarket) }
            )
        }
    }

    data class Failure(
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
            priceAmountCents =  "€%.2f".format(priceWithSupermarket.price.amountCents / 100.0),
            priceId = priceWithSupermarket.price.id,
            supermarketLogoUri = priceWithSupermarket.supermarket.logoUri,
            supermarketName = priceWithSupermarket.supermarket.name,
            recordedLabel = dateFormat.format(Date(priceWithSupermarket.price.recordedAtMillis)),
        )
    }
}
