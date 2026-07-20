package com.buildkt.pricetrack.feature.supermarketlist

import com.buildkt.mvi.MviSideEffects
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import javax.inject.Inject

@MviSideEffects(uiState = SupermarketListUiState::class)
class SupermarketListSideEffectsImpl @Inject constructor(
    private val supermarketRepository: SupermarketRepository,
) : SupermarketListSideEffectMap {

    override val paneLaunched = loadSupermarkets(supermarketRepository)

    override val deleteSupermarketClicked = deleteSupermarket(supermarketRepository)

    override val backClicked = null
    override val addSupermarketClicked = null
    override val supermarketClicked = null
    override val loadSupermarketsResultSuccess = null
    override val loadSupermarketsResultFailure = null
    override val deleteSupermarketResultSuccess = null
    override val deleteSupermarketResultFailure = null
}
