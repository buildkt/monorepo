package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val SupermarketListReducer: Reducer<SupermarketListUiState, SupermarketListIntent> = Reducer { state, intent ->
    when (intent) {
        is SupermarketListIntent.LoadSupermarketList -> state.copy(
            isLoading = true,
            isSelectionMode = intent.isSelectionMode,
            loadError = null
        )

        is SupermarketListIntent.LoadSupermarketsResult.Success -> state.copy(
            isLoading = false,
            supermarkets = intent.supermarkets,
            loadError = null,
        )

        is SupermarketListIntent.LoadSupermarketsResult.Failure -> state.copy(
            isLoading = false,
            loadError = intent.error,
        )

        is SupermarketListIntent.NavigateBack -> state

        is SupermarketListIntent.AddSupermarketClicked -> state

        is SupermarketListIntent.SupermarketClicked -> state
    }
}
