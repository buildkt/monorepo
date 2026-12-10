package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import kotlinx.coroutines.CancellationException

/** Loads every supermarket, answering with [SupermarketListIntent.LoadSupermarketsResult]. */
fun loadSupermarkets(
    repository: SupermarketRepository
): SideEffect<SupermarketListUiState, SupermarketListIntent, Nothing> =
    sideEffect { _, _ ->
        try {
            val supermarkets = repository.getAll()

            SupermarketListIntent.LoadSupermarketsResult.Success(supermarkets = supermarkets)
        } catch (e: AppErrorException) {
            SupermarketListIntent.LoadSupermarketsResult.Failure(e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            SupermarketListIntent.LoadSupermarketsResult.Failure(AppError.Unknown(e))
        }
    }

/**
 * The screen's side effects for platforms without the generated, Hilt-injected [SupermarketListSideEffects]
 * (desktop today). Navigation intents have none: the host app handles them.
 */
fun supermarketListSideEffectMap(
    repository: SupermarketRepository
): SideEffectMap<SupermarketListUiState, SupermarketListIntent, Nothing> {
    val load = loadSupermarkets(repository)
    return SideEffectMap { intent -> if (intent is SupermarketListIntent.LoadSupermarketList) load else null }
}
