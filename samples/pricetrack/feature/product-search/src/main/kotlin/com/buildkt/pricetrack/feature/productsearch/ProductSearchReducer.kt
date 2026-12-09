package com.buildkt.pricetrack.feature.productsearch

import androidx.paging.map
import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer
import kotlinx.coroutines.flow.map

@MviReducer
val ProductSearchReducer: Reducer<ProductSearchUiState, ProductSearchIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductSearchIntent.UpdateQuery -> state.copy(
            query = intent.query,
            isLoading = intent.query.isNotBlank() || state.selectedBrand != null
        )
        is ProductSearchIntent.UpdateSelectedBrand -> state.copy(
            selectedBrand = intent.brand,
            isLoading = state.query.isNotBlank() || intent.brand != null
        )
        is ProductSearchIntent.ClearSearch -> state.copy(
            query = "",
            selectedBrand = null,
            isLoading = false
        )
        is ProductSearchIntent.SearchResult.Success -> state.copy(
            isLoading = false,
            results = intent.results.map { pagingData ->
                pagingData.map { product -> ProductUiState(product) }
            },
            error = null
        )
        is ProductSearchIntent.SearchResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error
        )
        is ProductSearchIntent.LoadBrandsResult.Success -> state.copy(
            availableBrands = intent.brands
        )
        is ProductSearchIntent.LoadBrandsResult.Failure -> state // Silently fail brands loading
        is ProductSearchIntent.LoadBrands,
        is ProductSearchIntent.TriggerSearch,
        is ProductSearchIntent.ProductSelected,
        is ProductSearchIntent.NavigateBack -> state
    }
}
