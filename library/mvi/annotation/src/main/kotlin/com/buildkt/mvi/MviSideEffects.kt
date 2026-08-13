package com.buildkt.mvi

import kotlin.reflect.KClass

/**
 * Marks a class as a container for decoupled business logic (Side Effects) for a specific MVI pane.
 *
 * While simple side effects can be defined inline within the `NavHost`, larger features
 * benefit from moving this logic into a separate class. Annotating a class with
 * `@MviSideEffects` triggers the generation of a Hilt module that binds the class
 * to the generated `SideEffectMap` interface.
 *
 * ### Benefits:
 * - **Dependency Injection**: Use `@Inject` to access repositories and use cases.
 * - **Scalability**: Keeps your `NavHost` clean and manageable.
 * - **Testability**: Side effect classes can be tested in isolation from the UI.
 *
 * @param uiState The [KClass] of the screen's state. This links the side effects
 *        implementation to the corresponding `@MviScreen`.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class MviSideEffects(
    val uiState: KClass<*>
)
