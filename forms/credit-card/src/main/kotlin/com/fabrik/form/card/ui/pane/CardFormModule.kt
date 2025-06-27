package com.fabrik.form.card.ui.pane

import com.fabrik.form.card.model.validation.CardNumberValidator
import com.fabrik.form.card.model.validation.ExpiryDateValidator
import com.fabrik.form.card.model.validation.SecurityCodeValidator
import com.fabrik.mvi.Middleware
import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.multibindings.IntoSet
import javax.inject.Qualifier

@Module
@InstallIn(ViewModelComponent::class)
object CardFormModule {

    @Provides
    fun provideReducer(): Reducer<CardFormState, CardFormIntent> = CardFormStateReducer

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideCardNumberChangedMiddleware(): Middleware<CardFormState, CardFormIntent, *> =
        CardNumberChangedMiddleware()

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideDetectCardTypeMiddleware(): Middleware<CardFormState, CardFormIntent, *> =
        DetectCardTypeMiddleware()

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideValidateCardNumberMiddleware(cardNumberValidator: CardNumberValidator): Middleware<CardFormState, CardFormIntent, *> =
        ValidateCardNumberMiddleware(cardNumberValidator)

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideExpiryDateChangedMiddleware(): Middleware<CardFormState, CardFormIntent, *> =
        ExpiryDateChangedMiddleware()

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideValidateExpiryDateMiddleware(expiryDateValidator: ExpiryDateValidator): Middleware<CardFormState, CardFormIntent, *> =
        ValidateExpiryDateMiddleware(expiryDateValidator)

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideCardSecurityCodeChangedMiddleware(): Middleware<CardFormState, CardFormIntent, *> =
        CardSecurityCodeChangedMiddleware()

    @Provides
    @IntoSet
    @CardFormMiddleware
    fun provideValidateCardSecurityCodeMiddleware(securityCodeValidator: SecurityCodeValidator): Middleware<CardFormState, CardFormIntent, *> =
        ValidateCardSecurityCodeMiddleware(securityCodeValidator)
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CardFormMiddleware
