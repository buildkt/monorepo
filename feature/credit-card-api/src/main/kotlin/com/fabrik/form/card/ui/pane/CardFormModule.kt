package com.fabrik.form.card.ui.pane

import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object CardFormModule {

    @Provides
    fun provideReducer(): Reducer<CardFormState, CardFormIntent> = CardFormStateReducer()
}
