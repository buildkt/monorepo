package com.buildkt.pricetrack.feature.productsearch

import androidx.paging.PagingData
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Product
import kotlinx.coroutines.flow.Flow

sealed interface ProductSearchIntent {
    data class UpdateQuery(val query: String) : ProductSearchIntent
    data class UpdateSelectedBrand(val brand: String?) : ProductSearchIntent
    data class ProductSelected(val productId: String) : ProductSearchIntent
    data object NavigateBack : ProductSearchIntent
    data object ClearSearch : ProductSearchIntent
    data object TriggerSearch : ProductSearchIntent
    data object LoadBrands : ProductSearchIntent

    sealed interface SearchResult : ProductSearchIntent {
        data class Success(val results: Flow<PagingData<Product>>) : SearchResult
        data class Failure(val error: AppError) : SearchResult
    }

    sealed interface LoadBrandsResult : ProductSearchIntent {
        data class Success(val brands: List<String>) : LoadBrandsResult
        data class Failure(val error: AppError) : LoadBrandsResult
    }
}
