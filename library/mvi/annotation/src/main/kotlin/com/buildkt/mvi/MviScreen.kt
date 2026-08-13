package com.buildkt.mvi

import kotlin.reflect.KClass

/**
 * Designates a Composable function as the main entry point for an MVI-powered screen.
 *
 * Applying this annotation identifies a Composable as the "View" layer of a feature.
 * The BuildKt MVI annotation processor uses this to automatically generate the necessary
 * infrastructure to connect the UI to business logic and navigation.
 *
 * ### Generated Components:
 * - **ViewModel**: A platform-specific (e.g., Android `ViewModel`) holder that manages
 *   state and processes intents.
 * - **Navigation DSL**: A `NavGraphBuilder` extension function that allows defining
 *   the `Reducer` and `SideEffects` in a type-safe way.
 * - **Hilt Integration**: If Hilt is used, it generates the required factories and
 *   bindings for dependency injection.
 *
 * ### Usage Example:
 * ```kotlin
 * @MviScreen(
 *     uiState = ProfileUiState::class,
 *     intent = ProfileIntent::class
 * )
 * @Composable
 * fun ProfilePane(
 *     state: ProfileUiState,
 *     onIntent: (ProfileIntent) -> Unit
 * ) { ... }
 * ```
 *
 * @param uiState The data class or sealed interface representing the screen's state.
 * @param intent The sealed interface representing the user actions or events.
 * @param platform The target platform for code generation (defaults to Android).
 * @param requiresInitialState If `true`, the navigation DSL will require an `initialState`
 *        to be provided at runtime. Use this if the `uiState` has no default constructor.
 * @param generateNavigation Whether to generate the `NavGraphBuilder` extension. Defaults to `true`.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
annotation class MviScreen(
    val uiState: KClass<*>,
    val intent: KClass<*>,
    val platform: Platform = Platform.ANDROID,
    val requiresInitialState: Boolean = false,
    val generateNavigation: Boolean = true,
)

/**
 * An enumeration of the supported target platforms for code generation.
 * This allows the annotation processor to generate platform-specific boilerplate.
 */
enum class Platform {
    /** Generates code for Android, including `ViewModel`, `ViewModelProvider.Factory`, and `NavGraphBuilder` extensions. */
    ANDROID,
}
