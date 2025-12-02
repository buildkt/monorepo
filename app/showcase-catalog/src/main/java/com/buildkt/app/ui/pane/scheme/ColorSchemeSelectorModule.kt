package com.buildkt.app.ui.pane.scheme

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ColorSchemeSelectorModule {

    @Provides
    fun provideReducer(colorSchemeRepository: ColorSchemeRepository): Reducer<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent> =
        ColorSchemeSelectorReducer(repository = colorSchemeRepository)
}
