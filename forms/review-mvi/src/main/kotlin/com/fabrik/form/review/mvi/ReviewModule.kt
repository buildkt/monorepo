package com.fabrik.form.review.mvi

import com.fabrik.form.review.ReviewEvent
import com.fabrik.form.review.ReviewUiState
import com.fabrik.form.review.ReviewValidator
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
