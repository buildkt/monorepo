package com.fabrik.form.address

import androidx.compose.runtime.Composable
import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.form.address.domain.SaveAddressUseCase

@GenerateConfigurationDsl
data class AddressConfiguration(
    val presentation: AddressPresentation,
    val domain: AddressDomain,
)

data class AddressPresentation(
    val route: String,
    val topAppBar: @Composable () -> Unit,
)

data class AddressDomain(
    val saveAddressUseCase: SaveAddressUseCase,
)

const val AddressRoute = "address"
const val SavedAddressId = "address_id"
