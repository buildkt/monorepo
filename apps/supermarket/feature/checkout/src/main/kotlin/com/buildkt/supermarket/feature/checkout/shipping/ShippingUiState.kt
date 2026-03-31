package com.buildkt.supermarket.feature.checkout.shipping

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.DeliveryMethod

@Immutable
data class ShippingUiState(
    val isLoading: Boolean = true,
    val savedAddresses: List<AddressUiModel> = emptyList(),
    val selectedAddressId: String? = null,
    val showAddressForm: Boolean = false,
    val fullName: String = "",
    val fullNameError: String? = null,
    val phone: String = "",
    val phoneError: String? = null,
    val streetAddress: String = "",
    val streetAddressError: String? = null,
    val city: String = "",
    val cityError: String? = null,
    val state: String = "",
    val stateError: String? = null,
    val postalCode: String = "",
    val postalCodeError: String? = null,
    val country: String = "United States",
    val deliveryMethod: DeliveryMethod = DeliveryMethod.STANDARD,
    val error: String? = null,
) {
    val selectedAddress: AddressUiModel?
        get() = savedAddresses.find { it.id == selectedAddressId }

    val isFormValid: Boolean
        get() = if (showAddressForm) {
            fullName.isNotBlank() &&
                fullNameError == null &&
                phone.isNotBlank() &&
                phoneError == null &&
                streetAddress.isNotBlank() &&
                streetAddressError == null &&
                city.isNotBlank() &&
                cityError == null &&
                postalCode.isNotBlank() &&
                postalCodeError == null
        } else {
            selectedAddressId != null
        }

    val canContinue: Boolean
        get() = (selectedAddressId != null || isFormValid) && !isLoading
}

@Immutable
data class AddressUiModel(
    val id: String,
    val fullName: String,
    val formattedAddress: String,
    val isDefault: Boolean,
    val address: Address,
)
