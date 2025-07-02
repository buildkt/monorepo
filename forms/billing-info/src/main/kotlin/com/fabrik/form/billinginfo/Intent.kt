package com.fabrik.form.billinginfo

sealed interface BillingInfoIntent {
    data class FirstNameChanged(val value: String) : BillingInfoIntent
    data class LastNameChanged(val value: String) : BillingInfoIntent
    data class AddressChanged(val value: String) : BillingInfoIntent
    data class CityChanged(val value: String) : BillingInfoIntent
    data class ZipChanged(val value: String) : BillingInfoIntent

    object Submit : BillingInfoIntent
    object Saved : BillingInfoIntent
    data class SaveFailed(val error: String) : BillingInfoIntent
}