package com.fabrik.form.billinginfo.presentation

sealed interface BillingInfoIntent {
    data class FirstNameChanged(val value: String) : BillingInfoIntent
    data class FirstNameValidationError(val error: String?) : BillingInfoIntent

    data class LastNameChanged(val value: String) : BillingInfoIntent
    data class LastNameValidationError(val error: String?) : BillingInfoIntent

    object CompleteAddressForm : BillingInfoIntent

    object Submit : BillingInfoIntent
    object Saved : BillingInfoIntent
    data class SaveFailed(val error: String) : BillingInfoIntent
}