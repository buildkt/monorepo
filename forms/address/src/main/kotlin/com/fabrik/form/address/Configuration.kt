package com.fabrik.form.address

import androidx.compose.runtime.Composable
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.address.domain.SaveAddressUseCase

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

class AddressConfigurationBuilder {
    private var presentationBuilder = AddressPresentationBuilder()
    private var domainBuilder = AddressDomainBuilder()

    fun presentation(block: AddressPresentationBuilder.() -> Unit) {
        presentationBuilder.apply(block)
    }

    fun domain(block: AddressDomainBuilder.() -> Unit) {
        domainBuilder.apply(block)
    }

    fun build(): AddressConfiguration = AddressConfiguration(
        presentation = presentationBuilder.build(),
        domain = domainBuilder.build()
    )
}

class AddressPresentationBuilder {
    var route: String = AddressRoute
    var topAppBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Address") }

    fun build(): AddressPresentation = AddressPresentation(route, topAppBar)
}

class AddressDomainBuilder {
    var saveAddressUseCase: SaveAddressUseCase = SaveAddressUseCase()

    fun build(): AddressDomain = AddressDomain(saveAddressUseCase)
}

const val AddressRoute = "address"
const val SavedAddressId = "address_id"

val defaultAddressConfiguration: AddressConfigurationBuilder.() -> Unit = {
    domain {
        saveAddressUseCase = SaveAddressUseCase()
    }
    presentation {
        route = AddressRoute
        topAppBar = { DynamicTopAppBar(title = "Address") }
    }
}
