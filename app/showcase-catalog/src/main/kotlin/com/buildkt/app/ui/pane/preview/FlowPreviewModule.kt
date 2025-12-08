package com.buildkt.app.ui.pane.preview

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.app.data.TopAppBarRepository
import com.buildkt.mvi.Reducer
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
