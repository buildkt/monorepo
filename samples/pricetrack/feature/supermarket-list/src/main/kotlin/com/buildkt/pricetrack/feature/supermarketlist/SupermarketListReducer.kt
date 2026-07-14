package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.mvi.Reducer

val SupermarketListReducer: Reducer<SupermarketListUiState, SupermarketListIntent> = Reducer { state, intent ->
    when (intent) {
        is SupermarketListIntent.PaneLaunched,
        is SupermarketListIntent.DeleteSupermarketClicked -> state.copy(isLoading = true, error = null)

        is SupermarketListIntent.LoadSupermarketsResult.Success -> state.copy(
            isLoading = false,
            supermarkets = intent.supermarkets,
            error = null,
        )

        is SupermarketListIntent.LoadSupermarketsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is SupermarketListIntent.DeleteSupermarketResult.Success -> state
        is SupermarketListIntent.DeleteSupermarketResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is SupermarketListIntent.BackClicked,
        is SupermarketListIntent.AddSupermarketClicked,
        is SupermarketListIntent.SupermarketClicked -> state
    }
}
