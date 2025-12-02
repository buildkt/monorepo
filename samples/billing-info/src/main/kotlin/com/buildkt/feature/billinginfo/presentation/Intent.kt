package com.buildkt.feature.billinginfo.presentation

import com.buildkt.mvi.WithSideEffect

sealed interface BuyerInfoIntent {
    @WithSideEffect
    data class FirstNameChanged(val value: String) : BuyerInfoIntent
    @WithSideEffect
    data class FirstNameValidationError(val error: String?) : BuyerInfoIntent
    @WithSideEffect
    data class LastNameChanged(val value: String) : BuyerInfoIntent
    @WithSideEffect
    data class LastNameValidationError(val error: String?) : BuyerInfoIntent
    @WithSideEffect
    object SaveBuyerInfo : BuyerInfoIntent
    @WithSideEffect
    object BuyerInfoSaved : BuyerInfoIntent
}