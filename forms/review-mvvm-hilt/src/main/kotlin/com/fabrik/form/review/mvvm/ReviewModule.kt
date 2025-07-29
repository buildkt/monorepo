package com.fabrik.form.review.mvvm

import com.fabrik.form.review.ReviewValidator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
internal object ReviewModule {

    @Provides
    fun provideReviewRatingValidator() = ReviewValidator()

    @Provides
    fun provideSubmitReviewUseCase() = object : SubmitReviewUseCase {}
}
