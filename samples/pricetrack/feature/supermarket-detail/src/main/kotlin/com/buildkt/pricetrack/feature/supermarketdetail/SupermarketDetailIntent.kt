package com.buildkt.pricetrack.feature.supermarketdetail

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

sealed interface SupermarketDetailIntent {

    data class LoadSupermarket(val supermarketId: String) : SupermarketDetailIntent

    data object NavigateBack : SupermarketDetailIntent

    data object EditSupermarket : SupermarketDetailIntent

    data object DeleteSupermarket : SupermarketDetailIntent

    data object OpenMap : SupermarketDetailIntent

    sealed interface LoadSupermarketResult : SupermarketDetailIntent {
        data class Success(val supermarket: Supermarket) : LoadSupermarketResult
        data class Failure(val error: AppError) : LoadSupermarketResult
    }

    sealed interface DeleteSupermarketResult : SupermarketDetailIntent {
        data class Success(val supermarketId: String) : DeleteSupermarketResult
        data class Failure(val error: AppError) : DeleteSupermarketResult
    }
}
