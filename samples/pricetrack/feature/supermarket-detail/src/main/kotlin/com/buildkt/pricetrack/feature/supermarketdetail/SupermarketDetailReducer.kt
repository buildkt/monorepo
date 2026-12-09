package com.buildkt.pricetrack.feature.supermarketdetail

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val SupermarketDetailReducer: Reducer<SupermarketDetailUiState, SupermarketDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is SupermarketDetailIntent.LoadSupermarket -> state.copy(
            supermarketId = intent.supermarketId,
            isLoading = true,
            loadError = null,
        )

        is SupermarketDetailIntent.LoadSupermarketResult.Success -> state.copy(
            supermarket = intent.supermarket,
            isLoading = false,
        )

        is SupermarketDetailIntent.LoadSupermarketResult.Failure -> state.copy(
            loadError = intent.error,
            isLoading = false,
        )

        is SupermarketDetailIntent.DeleteSupermarketResult.Failure -> state.copy(
            loadError = intent.error,
        )

        else -> state
    }
}
