package com.fabrik.form.billinginfo.presentation

import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object BillingInfoModule {

    @Provides
    fun provideReducer(): Reducer<BillingInfoUiState, BillingInfoIntent> = BillingInfoReducer()
}
