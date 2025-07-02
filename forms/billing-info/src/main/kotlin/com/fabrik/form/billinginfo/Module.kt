
package com.fabrik.form.billinginfo
import com.fabrik.mvi.Middleware
import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BillingInfoMiddleware

@Module
@InstallIn(SingletonComponent::class)
object BillingInfoModule {

    @Provides
    fun provideReducer(): Reducer<BillingInfoUiState, BillingInfoIntent> = billingInfoReducer

    @Provides
    @IntoSet
    @BillingInfoMiddleware
    fun provideValidationMiddleware(): Middleware<BillingInfoUiState, BillingInfoIntent, *> =
        billingInfoValidationMiddleware

    @Provides
    @IntoSet
    @BillingInfoMiddleware
    fun provideSavingMiddleware(): Middleware<BillingInfoUiState, BillingInfoIntent, *> =
        billingInfoSavingMiddleware
}
