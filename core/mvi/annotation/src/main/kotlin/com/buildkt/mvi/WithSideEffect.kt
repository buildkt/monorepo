package com.buildkt.mvi

/**
 * Marks an Intent class as one that can trigger a SideEffect.
 *
 * The annotation processor uses this to automatically generate properties
 * in the`SideEffects` data class and its corresponding builder.
 * The generated property name will be derived from the annotated class name
 * (e.g., `LoadAddress` -> `loadAddress`).
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class WithSideEffect

