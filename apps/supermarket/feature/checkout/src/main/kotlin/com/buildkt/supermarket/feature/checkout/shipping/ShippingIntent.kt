package com.buildkt.supermarket.feature.checkout.shipping

import com.buildkt.mvi.TriggersSideEffect
import com.buildkt.supermarket.domain.DeliveryMethod

sealed interface ShippingIntent {

    @TriggersSideEffect
    data object PaneLaunched : ShippingIntent

    @TriggersSideEffect
    data object BackClicked : ShippingIntent

    data class AddressSelected(val addressId: String) : ShippingIntent

    data object ShowAddressForm : ShippingIntent

    data object HideAddressForm : ShippingIntent

    data class FullNameChanged(val value: String) : ShippingIntent

    data class PhoneChanged(val value: String) : ShippingIntent

    data class StreetAddressChanged(val value: String) : ShippingIntent

    data class CityChanged(val value: String) : ShippingIntent

    data class StateChanged(val value: String) : ShippingIntent

    data class PostalCodeChanged(val value: String) : ShippingIntent

    data class CountryChanged(val value: String) : ShippingIntent

    data class DeliveryMethodSelected(val method: DeliveryMethod) : ShippingIntent

    @TriggersSideEffect
    data object ContinueClicked : ShippingIntent

    sealed interface LoadResult : ShippingIntent {
        data class Success(
            val addresses: List<AddressUiModel>,
            val defaultAddressId: String?,
        ) : LoadResult

        data class Failure(val message: String) : LoadResult
    }

    sealed interface SaveAddressResult : ShippingIntent {
        data class Success(val addressId: String) : SaveAddressResult
        data class Failure(val message: String) : SaveAddressResult
    }
}
