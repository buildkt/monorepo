
package com.fabrik.form.billinginfo
import com.fabrik.mvi.Middleware

val billingInfoValidationMiddleware = Middleware<BillingInfoUiState, BillingInfoIntent, BillingInfoIntent> {
    if (it is BillingInfoIntent.Submit) {
        val errors = mutableListOf<BillingInfoIntent>()

        if (state.firstName.isBlank()) errors += BillingInfoIntent.FirstNameChanged(state.firstName)
        if (state.lastName.isBlank()) errors += BillingInfoIntent.LastNameChanged(state.lastName)
        if (state.address.isBlank()) errors += BillingInfoIntent.AddressChanged(state.address)
        if (state.city.isBlank()) errors += BillingInfoIntent.CityChanged(state.city)
        if (state.zip.isBlank()) errors += BillingInfoIntent.ZipChanged(state.zip)

        if (errors.isNotEmpty()) {
            errors.forEach { dispatch(it) }
        } else {
            dispatch(BillingInfoIntent.Submit)
        }
    }
}

val billingInfoSavingMiddleware = Middleware<BillingInfoUiState, BillingInfoIntent, BillingInfoIntent> {
    if (it is BillingInfoIntent.Submit) {
        kotlinx.coroutines.delay(1000) // Simulate delay
        if (state.firstName == "Error") {
            dispatch(BillingInfoIntent.SaveFailed("Something went wrong"))
        } else {
            dispatch(BillingInfoIntent.Saved)
        }
    }
}
