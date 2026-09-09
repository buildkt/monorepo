package com.buildkt.electronics.feature.detail

import com.buildkt.mvi.Reducer

val DetailReducer: Reducer<DetailUiState, DetailIntent> = Reducer { state, intent ->
    when (intent) {
        is DetailIntent.PaneLaunched -> state.copy(isLoading = true)

        DetailIntent.BackClicked -> state

        DetailIntent.FavoriteToggled -> state

        DetailIntent.BuyClicked -> state

        DetailIntent.ContactSellerClicked -> state

        is DetailIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            product = intent.product,
            error = null,
        )

        is DetailIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is DetailIntent.FavoriteToggleResult -> state.copy(
            product = state.product?.copy(isFavorite = intent.isFavorite)
        )
    }
}
