package com.buildkt.mvi

/**
 * Marks a screen's reducer, so the feature owns it instead of whoever wires navigation.
 *
 * Put it on a top-level `Reducer<UiState, Intent>` property. The processor matches it to the `@MviScreen` with the
 * same `uiState` and `intent` types and makes it the default of the generated config's `reducer` and of the generated
 * `ViewModel` factory's `reducer` parameter, so the navigation DSL no longer needs `reducer = …`. Setting `reducer`
 * in the DSL still overrides it, for example in a test.
 *
 * ```kotlin
 * @MviReducer
 * val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent -> … }
 * ```
 *
 * Without an `@MviReducer`, the generated default ignores every intent, and the processor warns.
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.SOURCE)
annotation class MviReducer
