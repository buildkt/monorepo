
package com.fabrik.form.address

import com.fabrik.mvi.Middleware
import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.multibindings.IntoSet
import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AddressFormMiddleware

@Module
@InstallIn(ViewModelComponent::class)
object AddressModule {

    @Provides
    fun provideReducer(): Reducer<AddressUiState, AddressIntent> = addressReducer

    @Provides
    @IntoSet
    @AddressFormMiddleware
    fun provideMiddleware(): Middleware<AddressUiState, AddressIntent, *> = addressMiddleware
}
