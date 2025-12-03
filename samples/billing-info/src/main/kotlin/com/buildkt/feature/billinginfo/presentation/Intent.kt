package com.buildkt.feature.billinginfo.presentation

import com.buildkt.mvi.TriggersSideEffect

sealed interface BuyerInfoIntent {
    @TriggersSideEffect
    data class FirstNameChanged(val value: String) : BuyerInfoIntent
    @TriggersSideEffect
    data class FirstNameValidationError(val error: String?) : BuyerInfoIntent
    @TriggersSideEffect
    data class LastNameChanged(val value: String) : BuyerInfoIntent
    @TriggersSideEffect
    data class LastNameValidationError(val error: String?) : BuyerInfoIntent
    @TriggersSideEffect
    object SaveBuyerInfo : BuyerInfoIntent
    @TriggersSideEffect
    object BuyerInfoSaved : BuyerInfoIntent
}