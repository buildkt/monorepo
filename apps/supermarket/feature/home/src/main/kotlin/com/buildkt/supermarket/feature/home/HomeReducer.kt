package com.buildkt.supermarket.feature.home

import com.buildkt.mvi.Reducer

val HomeReducer: Reducer<HomeUiState, HomeIntent> = Reducer { state, intent ->
    when (intent) {
        HomeIntent.PaneLaunched,
        HomeIntent.Refresh -> state.copy(isLoading = true, error = null)

        is HomeIntent.ProductClicked,
        is HomeIntent.PromotionClicked,
        is HomeIntent.SeeAllClicked -> state

        is HomeIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            userName = intent.userName,
            weekendDeals = intent.weekendDeals,
            dailyOffers = intent.dailyOffers,
            featuredProducts = intent.featuredProducts,
            error = null,
        )

        is HomeIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}
