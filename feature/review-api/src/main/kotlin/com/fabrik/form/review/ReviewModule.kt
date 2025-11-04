package com.fabrik.form.review

import com.fabrik.mvi.Reducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object ReviewModule {

    @Provides
    fun provideReviewReducer(): Reducer<ReviewUiState<String>, ReviewEvent> = ReviewReducer(reviewValidator = ReviewValidator())
}
