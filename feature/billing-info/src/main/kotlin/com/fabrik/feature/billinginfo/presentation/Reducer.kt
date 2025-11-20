package com.fabrik.feature.billinginfo.presentation

import com.fabrik.mvi.Reducer

class BuyerInfoReducer(
    private val sideEffects: BuyerInfoSideEffects
): Reducer<BuyerInfoUiState, BuyerInfoIntent>() {

    override fun BuyerInfoUiState.reduce(intent: BuyerInfoIntent) = when (intent) {
        is BuyerInfoIntent.FirstNameChanged -> copy(
            firstName = intent.value, firstNameError = null
        )
        is BuyerInfoIntent.FirstNameValidationError -> copy(
            firstNameError = intent.error
        )
        is BuyerInfoIntent.LastNameChanged -> copy(
            lastName = intent.value, lastNameError = null
        )
        is BuyerInfoIntent.LastNameValidationError -> copy(
            lastNameError = intent.error
        )
        is BuyerInfoIntent.SaveBuyerInfo -> copy(
            isLoading = true,
        )
        is BuyerInfoIntent.BuyerInfoSaved -> copy(
            isLoading = true,
        )
    }

    override fun sideEffect(state: BuyerInfoUiState, intent: BuyerInfoIntent) = when (intent) {
        is BuyerInfoIntent.FirstNameChanged -> sideEffects.validateName
        is BuyerInfoIntent.LastNameChanged -> sideEffects.validateLasName
        is BuyerInfoIntent.SaveBuyerInfo -> sideEffects.saveBuyerInfo
        is BuyerInfoIntent.BuyerInfoSaved -> sideEffects.buyerInfoSaved
        else -> null
    }
}
