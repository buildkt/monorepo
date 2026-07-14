package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.pricetrack.domain.Supermarket
sealed interface SupermarketListIntent {
    data object PaneLaunched : SupermarketListIntent
    data object BackClicked : SupermarketListIntent
    data object AddSupermarketClicked : SupermarketListIntent
    data class SupermarketClicked(val supermarketId: String) : SupermarketListIntent
    data class DeleteSupermarketClicked(val supermarketId: String) : SupermarketListIntent

    sealed interface LoadSupermarketsResult : SupermarketListIntent {
        data class Success(val supermarkets: List<Supermarket>) : LoadSupermarketsResult
        data class Failure(val message: String) : LoadSupermarketsResult
    }

    sealed interface DeleteSupermarketResult : SupermarketListIntent {
        data object Success : DeleteSupermarketResult
        data class Failure(val message: String) : DeleteSupermarketResult
    }
}
