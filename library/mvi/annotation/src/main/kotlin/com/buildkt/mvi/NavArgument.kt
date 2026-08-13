package com.buildkt.mvi

/**
 * Identifies a parameter in an `@MviScreen` Composable as a navigation argument.
 *
 * Parameters marked with this annotation are automatically extracted from the
 * `NavBackStackEntry` by the generated navigation code and passed directly to
 * your Composable. This eliminates the need for manual argument retrieval.
 *
 * ### Supported Types:
 * The processor supports standard primitive types (`String`, `Int`, `Boolean`, etc.)
 * that are natively supported by the Jetpack Navigation Component.
 *
 * ### Example:
 * ```kotlin
 * @MviScreen(...)
 * @Composable
 * fun ProductDetailsPane(
 *     state: ProductUiState,
 *     onIntent: (ProductIntent) -> Unit,
 *     @NavArgument productId: String // Automatically extracted from route "details/{productId}"
 * ) { ... }
 * ```
 */
@Target(AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.SOURCE)
annotation class NavArgument
