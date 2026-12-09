package com.buildkt.pricetrack.feature.productsearch

import com.buildkt.pricetrack.domain.AppError

sealed interface ProductSearchIntent {
    data class UpdateQuery(val query: String) : ProductSearchIntent
    data class UpdateSelectedBrand(val brand: String?) : ProductSearchIntent
    data class ProductSelected(val productId: String) : ProductSearchIntent
    data object NavigateBack : ProductSearchIntent
    data object LoadBrands : ProductSearchIntent

    sealed interface LoadBrandsResult : ProductSearchIntent {
        data class Success(val brands: List<String>) : LoadBrandsResult
        data class Failure(val error: AppError) : LoadBrandsResult
    }
}
