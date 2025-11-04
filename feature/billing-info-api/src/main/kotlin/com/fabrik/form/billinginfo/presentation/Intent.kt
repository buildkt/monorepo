package com.fabrik.form.billinginfo.presentation

sealed interface BillingInfoIntent {

    data class FirstNameChanged(val value: String) : BillingInfoIntent
    data class FirstNameValidationError(val error: String?) : BillingInfoIntent

    data class LastNameChanged(val value: String) : BillingInfoIntent
    data class LastNameValidationError(val error: String?) : BillingInfoIntent

    object BuyerInfoCompleted : BillingInfoIntent

    object CompleteAddressForm : BillingInfoIntent

    data class SaveBillingInfo(val addressId: String) : BillingInfoIntent
    object BillingInfoSaved : BillingInfoIntent
    data class BillingInfoSaveError(val error: String) : BillingInfoIntent
}