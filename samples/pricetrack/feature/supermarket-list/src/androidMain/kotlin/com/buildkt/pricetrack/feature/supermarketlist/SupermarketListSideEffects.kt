package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.mvi.MviSideEffects
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import javax.inject.Inject

/**
 * The Android wiring of the screen's side effects: Hilt injects it, and it extends the map the MVI code generator
 * writes for the Android target only. The logic itself is shared, in `commonMain`.
 */
@MviSideEffects(uiState = SupermarketListUiState::class)
class SupermarketListSideEffects @Inject constructor(private val supermarketRepository: SupermarketRepository) :
    SupermarketListSideEffectMap() {

    override val loadSupermarketList get() = loadSupermarkets(supermarketRepository)
}
