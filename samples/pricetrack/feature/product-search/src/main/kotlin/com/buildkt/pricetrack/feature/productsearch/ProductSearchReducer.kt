package com.buildkt.pricetrack.feature.productsearch

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

/** The results follow the query and brand through [ProductSearchPagingStream]; the reducer only records them. */
@MviReducer
val ProductSearchReducer: Reducer<ProductSearchUiState, ProductSearchIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductSearchIntent.UpdateQuery -> state.copy(query = intent.query)
        is ProductSearchIntent.UpdateSelectedBrand -> state.copy(selectedBrand = intent.brand)
        is ProductSearchIntent.LoadBrandsResult.Success -> state.copy(
            availableBrands = intent.brands
        )
        is ProductSearchIntent.LoadBrandsResult.Failure -> state // Silently fail brands loading
        is ProductSearchIntent.LoadBrands,
        is ProductSearchIntent.ProductSelected,
        is ProductSearchIntent.NavigateBack -> state
    }
}
