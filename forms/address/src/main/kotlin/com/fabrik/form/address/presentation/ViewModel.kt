package com.fabrik.form.address.presentation

import androidx.lifecycle.ViewModelProvider
import com.fabrik.form.address.domain.SaveAddressUseCase
import com.fabrik.mvi.ViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

class AddressViewModel @AssistedInject constructor(
    private val reducerFactory: AddressReducer.Factory,
    @Assisted private val saveAddressUseCase: SaveAddressUseCase
) : ViewModel<AddressUiState, AddressIntent>(
    initialState = AddressUiState(),
    reducer = reducerFactory.create(saveAddressUseCase)
) {

    @AssistedFactory interface Factory {
        fun create(saveAddressUseCase: SaveAddressUseCase): AddressViewModel
    }

    companion object {

        fun provideFactory(factory: Factory, saveAddressUseCase: SaveAddressUseCase) = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = factory.create(saveAddressUseCase) as T
        }
    }
}

@EntryPoint
@InstallIn(ActivityComponent::class)
interface ViewModelFactoryProvider {
    fun addressViewModelFactory(): AddressViewModel.Factory
}
