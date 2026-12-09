package com.buildkt.pricetrack.feature.productdetail

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer
import kotlin.math.roundToInt

internal const val MILLIS_PER_DAY = 86_400_000f

@MviReducer
val ProductDetailReducer: Reducer<ProductDetailUiState, ProductDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductDetailIntent.LoadProduct,
        is ProductDetailIntent.DeleteProduct -> state.copy(
            isLoading = true,
            error = null
        )

        is ProductDetailIntent.LoadProductResult.Success -> {
            val sortedPrices = intent.prices
                .sortedBy { it.price.recordedAtMillis }
            val minTimestamp = sortedPrices
                .firstOrNull()
                ?.price
                ?.recordedAtMillis
                ?: 0L

            state.copy(
                isLoading = false,
                productId = intent.product.id,
                productName = intent.product.name,
                productHelperText = intent.product.helperText,
                imageUrl = intent.product.imageUrl,
                prices = intent.prices
                    .groupBy { record -> record.supermarket }
                    .mapNotNull { (_, records) -> records.maxBy { it.price.recordedAtMillis } }
                    .map { PriceWithSupermarketUiState(it) },
                allRecordings = intent.prices
                    .sortedByDescending { it.price.recordedAtMillis }
                    .map { PriceWithSupermarketUiState(it) },
                chartMinTimestamp = minTimestamp,
                chartSeries = sortedPrices
                    .groupBy { it.supermarket.id }
                    .filter { (_, priceRecords) -> priceRecords.size > 1 }
                    .map { (supermarketId, records) ->
                        val supermarket = records.first().supermarket

                        ChartSeriesUiState(
                            supermarketId = supermarketId,
                            supermarketName = supermarket.name,
                            points = records
                                .sortedBy { it.price.recordedAtMillis }
                                .map { record ->
                                    ChartPricePointUiState(
                                        recordedAtMillis = record.price.recordedAtMillis,
                                        x = toChartX(
                                            recordedAtMillis = record.price.recordedAtMillis,
                                            minTimestamp = minTimestamp,
                                        ),
                                        price = record.price.amountCents / 100f,
                                    )
                                },
                        )
                    },
                error = null,
            )
        }

        is ProductDetailIntent.LoadProductResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        is ProductDetailIntent.DeleteProductResult.Success,
        is ProductDetailIntent.DeleteProductResult.Failure,
        is ProductDetailIntent.NavigateBack,
        is ProductDetailIntent.EditProduct,
        is ProductDetailIntent.AddPrice,
        is ProductDetailIntent.EditPrice -> state

        is ProductDetailIntent.SelectSupermarket -> state.copy(
            selectedSupermarketName = intent.supermarketName,
            supermarketLogoUrl = intent.supermarketLogoUri,
        )

        is ProductDetailIntent.DismissSupermarketSheet -> state.copy(
            selectedSupermarketName = null,
        )
    }
}

private fun toChartX(
    recordedAtMillis: Long,
    minTimestamp: Long,
): Float {
    val days = (recordedAtMillis - minTimestamp) / MILLIS_PER_DAY

    // Vico supports a maximum of 4 decimal places.
    return (days * 10_000.0)
        .roundToInt()
        .toFloat() / 10_000f
}
