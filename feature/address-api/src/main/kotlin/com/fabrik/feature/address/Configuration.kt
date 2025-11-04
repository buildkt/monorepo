package com.fabrik.feature.address

import androidx.compose.runtime.Composable
import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.feature.address.domain.SaveAddressUseCase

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
