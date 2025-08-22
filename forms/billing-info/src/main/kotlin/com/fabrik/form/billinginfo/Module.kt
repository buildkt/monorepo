
package com.fabrik.form.billinginfo

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffectHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object BillingInfoModule {

    @Provides
    fun provideReducer(): Reducer<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect> = billingInfoReducer

    @Provides
    fun provideSideEffectHandler(): SideEffectHandler<BillingInfoUiState, BillingInfoIntent, BillingInfoSideEffect> = sideEffectHandler
}
