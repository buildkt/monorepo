package com.fabrik.form.address

import androidx.compose.runtime.Composable
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.address.domain.SaveAddressUseCase

data class AddressConfiguration (
    val presentation: AddressPresentation = AddressPresentation(),
    val domain: AddressDomain = AddressDomain()
)

data class AddressPresentation(
    val route: String = AddressRoute,
    val topAppBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Address") }
)

data class AddressDomain(
    val saveAddressUseCase: SaveAddressUseCase = SaveAddressUseCase()
)

const val AddressRoute = "address"

const val SavedAddressId = "address_id"

