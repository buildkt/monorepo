package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

sealed interface SupermarketListIntent {

    data object LoadSupermarketList : SupermarketListIntent

    data object NavigateBack : SupermarketListIntent

    data object AddSupermarketClicked : SupermarketListIntent

    data class SupermarketClicked(val supermarketId: String) : SupermarketListIntent

    data class OpenSupermarketWebsite(val supermarketUrl: String) : SupermarketListIntent

    sealed interface LoadSupermarketsResult : SupermarketListIntent {
        data class Success(val supermarkets: List<Supermarket>) : LoadSupermarketsResult
        data class Failure(val error: AppError) : LoadSupermarketsResult
    }
}
