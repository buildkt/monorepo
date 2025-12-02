package com.buildkt.feature.billinginfo.presentation

import com.buildkt.mvi.Reducer

class BuyerInfoReducer: Reducer<BuyerInfoUiState, BuyerInfoIntent>() {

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
}
