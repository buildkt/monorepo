package com.buildkt.app.ui.pane.top

import com.buildkt.app.data.TopAppBarRepository
import com.buildkt.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object TopBarSelectorModule {

    @Provides
    fun provideReducer(topAppBarRepository: TopAppBarRepository): Reducer<TopBarSelectorUiState, TopBarSelectorIntent> =
        TopBarSelectorReducer(repository = topAppBarRepository)
}
