package com.fabrik.feature.address.presentation

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class AddressConfiguration(
    val route: String,
    val sideEffects: AddressSideEffects,
)

data class AddressSideEffects(
    val addressSaved: SideEffect<AddressUiState, AddressIntent> = noOpSideEffect(),
    val saveAddress: SideEffect<AddressUiState, AddressIntent> = noOpSideEffect(),
    val validateCity: SideEffect<AddressUiState, AddressIntent> = ValidateCity,
    val validateCountry: SideEffect<AddressUiState, AddressIntent> = ValidateCounty,
    val validateStreet: SideEffect<AddressUiState, AddressIntent> = ValidateStreet,
    val validateZipCode: SideEffect<AddressUiState, AddressIntent> = ValidateZipCode,
)
