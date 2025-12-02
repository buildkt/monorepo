package com.buildkt.app.ui.pane.settings

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object SettingsModule {

    @Provides
    fun provideReducer(colorSchemeRepository: ColorSchemeRepository): Reducer<SettingsUIState, SettingsIntent> =
        SettingsReducer(repository = colorSchemeRepository)
}
