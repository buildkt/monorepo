package com.fabrik.feature.address.presentation

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class AddressConfiguration(
    val route: String,
    val sideEffects: AddressSideEffects,
)

data class AddressSideEffects(
    val addressSaved: SideEffect<AddressUiState, AddressIntent> = NoOpSideEffect(),
    val saveAddress: SideEffect<AddressUiState, AddressIntent> = NoOpSideEffect(),
    val validateCity: SideEffect<AddressUiState, AddressIntent> = ValidateCity,
    val validateCountry: SideEffect<AddressUiState, AddressIntent> = ValidateCounty,
    val validateStreet: SideEffect<AddressUiState, AddressIntent> = ValidateStreet,
    val validateZipCode: SideEffect<AddressUiState, AddressIntent> = ValidateZipCode,
)
