package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.mvi.TriggersSideEffect

sealed interface SupermarketListIntent {
    @TriggersSideEffect
    data object PaneLaunched : SupermarketListIntent

    @TriggersSideEffect
    data object BackClicked : SupermarketListIntent

    @TriggersSideEffect
    data object AddSupermarketClicked : SupermarketListIntent

    @TriggersSideEffect
    data class SupermarketClicked(val supermarketId: String) : SupermarketListIntent

    @TriggersSideEffect
    data class DeleteSupermarketClicked(val supermarketId: String) : SupermarketListIntent

    sealed interface LoadSupermarketsResult : SupermarketListIntent {
        @TriggersSideEffect
        data class Success(val supermarkets: List<Supermarket>) : LoadSupermarketsResult
        @TriggersSideEffect
        data class Failure(val message: String) : LoadSupermarketsResult
    }

    sealed interface DeleteSupermarketResult : SupermarketListIntent {

        @TriggersSideEffect
        data object Success : DeleteSupermarketResult
        @TriggersSideEffect
        data class Failure(val message: String) : DeleteSupermarketResult
    }
}
