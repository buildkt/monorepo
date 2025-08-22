
package com.fabrik.form.address

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffectHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object AddressModule {

    @Provides
    fun provideReducer(): Reducer<AddressUiState, AddressIntent, AddressSideEffect> = addressReducer

    @Provides
    fun provideMiddleware(): SideEffectHandler<AddressUiState, AddressIntent, AddressSideEffect> = addressSideEffectHandler
}
