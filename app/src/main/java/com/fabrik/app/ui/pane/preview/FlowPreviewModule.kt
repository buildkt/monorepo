package com.fabrik.app.ui.pane.preview

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.app.data.TopAppBarRepository
import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object FlowPreviewModule {

    @Provides
    fun provideReducer(
        colorSchemeRepository: ColorSchemeRepository,
        topAppBarRepository: TopAppBarRepository
    ): Reducer<FlowPreviewUIState, FlowPreviewIntent> = FlowPreviewReducer(colorSchemeRepository, topAppBarRepository)
}
