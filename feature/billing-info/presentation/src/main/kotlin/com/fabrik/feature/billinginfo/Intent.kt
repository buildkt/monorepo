package com.fabrik.feature.billinginfo

sealed interface BuyerInfoIntent {

    data class FirstNameChanged(val value: String) : BuyerInfoIntent
    data class FirstNameValidationError(val error: String?) : BuyerInfoIntent

    data class LastNameChanged(val value: String) : BuyerInfoIntent
    data class LastNameValidationError(val error: String?) : BuyerInfoIntent

    object SaveBuyerInfo : BuyerInfoIntent
    object BuyerInfoSaved : BuyerInfoIntent
}