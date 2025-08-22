package com.fabrik.app.ui.pane.color

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ColorSelectorModule {

    @Provides
    fun provideReducer(colorSchemeRepository: ColorSchemeRepository): Reducer<ColorSelectorUIState, ColorSelectorIntent> = colorSelectorReducer(
        colorSchemeRepository = colorSchemeRepository
    )
}
