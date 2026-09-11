package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import java.text.DateFormat
import java.util.Date

@Immutable
data class ProductDetailUiState(
    val productId: String = "",
    val productName: String = "",
    val productHelperText: String? = null,
    val imageUrl: String? = null,
    val prices: List<PriceWithSupermarketUiState> = emptyList(),
    val allRecordings: List<PriceWithSupermarketUiState> = emptyList(),
    val selectedSupermarketName: String? = null,
    val supermarketLogoUrl: String? = null,
    val chartSeries: List<ChartSeriesUiState> = emptyList(),
    val chartMinTimestamp: Long = 0L,
    val isLoading: Boolean = false,
    val error: AppError? = null,
)

data class ChartSeriesUiState(
    val supermarketId: String,
    val supermarketName: String,
    val points: List<ChartPricePointUiState>,
)

data class ChartPricePointUiState(
    val recordedAtMillis: Long,
    val x: Float,
    val price: Float,
)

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
