package com.fabrik.feature.address

import com.fabrik.feature.address.domain.SaveAddressUseCaseImpl
import com.fabrik.feature.address.domain.SaveAddressUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

/**
 * Hilt module that provides the default concrete implementations for the use case interfaces.
 */
@Module
@InstallIn(ActivityComponent::class)
abstract class AddressUseCaseModule {

    @Binds
    @AddressSaveAddressUseCase
    abstract fun bindAddressSaveAddressUseCase(
        saveAddressUseCaseImpl: SaveAddressUseCaseImpl
    ): SaveAddressUseCase
}