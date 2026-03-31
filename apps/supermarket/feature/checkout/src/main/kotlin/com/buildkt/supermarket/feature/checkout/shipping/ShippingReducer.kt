package com.buildkt.supermarket.feature.checkout.shipping

import com.buildkt.mvi.Reducer

val ShippingReducer: Reducer<ShippingUiState, ShippingIntent> = Reducer { state, intent ->
    when (intent) {
        ShippingIntent.PaneLaunched -> state.copy(isLoading = true, error = null)

        ShippingIntent.BackClicked -> state

        is ShippingIntent.AddressSelected -> state.copy(
            selectedAddressId = intent.addressId,
            showAddressForm = false,
        )

        ShippingIntent.ShowAddressForm -> state.copy(showAddressForm = true)

        ShippingIntent.HideAddressForm -> state.copy(showAddressForm = false)

        is ShippingIntent.FullNameChanged -> state.copy(
            fullName = intent.value,
            fullNameError = if (intent.value.length < 2) "Name must be at least 2 characters" else null,
        )

        is ShippingIntent.PhoneChanged -> state.copy(
            phone = intent.value,
            phoneError = if (!intent.value.matches(Regex("^[0-9+\\-\\s()]{7,}$"))) "Invalid phone number" else null,
        )

        is ShippingIntent.StreetAddressChanged -> state.copy(
            streetAddress = intent.value,
            streetAddressError = if (intent.value.length < 5) "Address must be at least 5 characters" else null,
        )

        is ShippingIntent.CityChanged -> state.copy(
            city = intent.value,
            cityError = if (intent.value.isBlank()) "City is required" else null,
        )

        is ShippingIntent.StateChanged -> state.copy(
            state = intent.value,
            stateError = if (intent.value.isBlank()) "State is required" else null,
        )

        is ShippingIntent.PostalCodeChanged -> state.copy(
            postalCode = intent.value,
            postalCodeError = if (!intent.value.matches(
                    Regex("^[0-9]{5}(-[0-9]{4})?$")
                )
            ) {
                "Invalid postal code"
            } else {
                null
            },
        )

        is ShippingIntent.CountryChanged -> state.copy(country = intent.value)

        is ShippingIntent.DeliveryMethodSelected -> state.copy(deliveryMethod = intent.method)

        ShippingIntent.ContinueClicked -> state.copy(isLoading = true)

        is ShippingIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            savedAddresses = intent.addresses,
            selectedAddressId = intent.defaultAddressId,
            error = null,
        )

        is ShippingIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ShippingIntent.SaveAddressResult.Success -> state.copy(
            isLoading = false,
            selectedAddressId = intent.addressId,
            showAddressForm = false,
        )

        is ShippingIntent.SaveAddressResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}
