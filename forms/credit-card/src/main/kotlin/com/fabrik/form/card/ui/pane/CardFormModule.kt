package com.fabrik.form.card.ui.pane

import com.fabrik.form.card.model.validation.CardNumberValidator
import com.fabrik.form.card.model.validation.ExpiryDateValidator
import com.fabrik.form.card.model.validation.SecurityCodeValidator
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffectHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object CardFormModule {

    @Provides
    fun provideReducer(): Reducer<CardFormState, CardFormIntent, CardSideEffect> = CardFormStateReducer

    @Provides
    fun provideSideEffectHandler(): SideEffectHandler<CardFormState, CardFormIntent, CardSideEffect> = CardSideEffectHandler(
        cardNumberValidator = CardNumberValidator(),
        securityCodeValidator = SecurityCodeValidator(),
        expiryDateValidator = ExpiryDateValidator()
    )
}
