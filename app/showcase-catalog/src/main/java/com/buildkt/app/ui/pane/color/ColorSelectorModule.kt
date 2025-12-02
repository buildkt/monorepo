package com.buildkt.app.ui.pane.color

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object ColorSelectorModule {

    @Provides
    fun provideReducer(colorSchemeRepository: ColorSchemeRepository): Reducer<ColorSelectorUIState, ColorSelectorIntent> = ColorSelectorReducer(
        repository = colorSchemeRepository
    )
}
