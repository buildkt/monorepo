package com.fabrik.form.billinginfo

import com.fabrik.form.billinginfo.BillingInfoIntent.AddressChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.CityChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.FirstNameChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.LastNameChanged
import com.fabrik.form.billinginfo.BillingInfoIntent.SaveFailed
import com.fabrik.form.billinginfo.BillingInfoIntent.Saved
import com.fabrik.form.billinginfo.BillingInfoIntent.Submit
import com.fabrik.form.billinginfo.BillingInfoIntent.ZipChanged
import com.fabrik.mvi.SideEffectHandler

val sideEffectHandler = object : SideEffectHandler<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect> {

    override suspend fun handle(state: BillingInfoUiState, effect: BillingInfoSideEffect, onNewIntent: (BillingInfoIntent) -> Unit) {
        when (effect) {
            is BillingInfoSideEffect.ValidateBillingInfo -> {
                val errors = mutableListOf<BillingInfoIntent>()
                if (state.firstName.isBlank()) errors += FirstNameChanged(state.firstName)
                if (state.lastName.isBlank()) errors += LastNameChanged(state.lastName)
                if (state.address.isBlank()) errors += AddressChanged(state.address)
                if (state.city.isBlank()) errors += CityChanged(state.city)
                if (state.zip.isBlank()) errors += ZipChanged(state.zip)

                if (errors.isNotEmpty()) {
                    errors.forEach { onNewIntent(it) }
                } else {
                    onNewIntent(Submit)
                }
            }

            BillingInfoSideEffect.SubmitBillingInfo -> {
                    kotlinx.coroutines.delay(1000) // Simulate delay
                    if (state.firstName == "Error") {
                        onNewIntent(SaveFailed("Something went wrong"))
                    } else {
                        onNewIntent(Saved)
                    }
                }
            }
        }
    }