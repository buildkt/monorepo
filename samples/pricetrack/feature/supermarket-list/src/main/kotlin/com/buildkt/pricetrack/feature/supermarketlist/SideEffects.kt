package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import com.buildkt.mvi.sideEffect

fun loadSupermarkets(repository: SupermarketRepository) =
    sideEffect<SupermarketListUiState, SupermarketListIntent> { _, _ ->
        try {
            SupermarketListIntent.LoadSupermarketsResult.Success(
                supermarkets = repository.getAll(),
            )
        } catch (e: Exception) {
            SupermarketListIntent.LoadSupermarketsResult.Failure(e.message.orEmpty())
        }
    }

fun deleteSupermarket(repository: SupermarketRepository) =
    sideEffect<SupermarketListUiState, SupermarketListIntent> { _, intent ->
        if (intent !is SupermarketListIntent.DeleteSupermarketClicked) return@sideEffect null
        try {
            repository.delete(intent.supermarketId)
            SupermarketListIntent.DeleteSupermarketResult.Success
        } catch (e: Exception) {
            SupermarketListIntent.DeleteSupermarketResult.Failure(e.message.orEmpty())
        }
    }
