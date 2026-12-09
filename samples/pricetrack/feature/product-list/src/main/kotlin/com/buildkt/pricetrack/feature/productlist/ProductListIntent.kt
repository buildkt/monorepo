package com.buildkt.pricetrack.feature.productlist

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Product

sealed interface ProductListIntent {

    data object AddNewProduct : ProductListIntent

    data class HandleSavedState(val savedState: ProductListSavedState) : ProductListIntent

    data object NavigateToSupermarketList : ProductListIntent

    data class ProductSelected(val productId: String) : ProductListIntent

    data class PromptForRestoreDeletedProduct(val productId: String) : ProductListIntent

    data object NavigateToSearch : ProductListIntent

    data class RestoreDeletedProductAccepted(val productId: String) : ProductListIntent

    data object RestoreDeletedProductRejected : ProductListIntent

    sealed interface RestoreDeletedProductResult : ProductListIntent {

        data class Success(val product: Product) : RestoreDeletedProductResult

        data class Failure(val productId: String, val error: AppError) : RestoreDeletedProductResult
    }
}
