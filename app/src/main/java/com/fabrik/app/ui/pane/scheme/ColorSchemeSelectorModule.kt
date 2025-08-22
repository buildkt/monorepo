package com.fabrik.app.ui.pane.scheme

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ColorSchemeSelectorModule {

    @Provides
    fun provideReducer(colorSchemeRepository: ColorSchemeRepository): Reducer<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent> =
        colorSchemeSelectorReducer(
            colorSchemeRepository = colorSchemeRepository
        )
}
