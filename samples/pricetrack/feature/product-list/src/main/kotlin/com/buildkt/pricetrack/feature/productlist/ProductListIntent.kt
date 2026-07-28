package com.buildkt.pricetrack.feature.productlist

sealed interface ProductListIntent {

    data object PaneLaunched : ProductListIntent

    data object RefreshRequested : ProductListIntent

    data object AddProductClicked : ProductListIntent

    data class ProductClicked(val productId: String) : ProductListIntent

    data class ShowNavigationResult(val  productListResult: ProductListResult? = null) : ProductListIntent

    data object SupermarketsClicked : ProductListIntent

    sealed interface LoadProductsResult : ProductListIntent {

        data class Success(val products: List<com.buildkt.pricetrack.domain.Product>) : LoadProductsResult

        data class Failure(val message: String) : LoadProductsResult
    }
}
