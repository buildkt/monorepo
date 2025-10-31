package com.fabrik.mvi

/**
 * Placed on an MVI Reducer class to auto-generate the corresponding ViewModel.
 * The annotated Reducer MUST:
 * - Implement the`Reducer` interface with defined UiState and Intent types.
 * - Have a constructor annotated with `@AssistedInject`.
 * - Define an inner `AssistedFactory` interface named `Factory`.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class GenerateViewModel
