package com.buildkt.mvi

import kotlin.reflect.KClass

/**
 * Marks a class as the container for business logic (side effects) for a specific MVI pane.
 *
 * This annotation triggers the generation of a Hilt module that binds the annotated class
 * to the generated SideEffectMap interface. This allows the side effects to be injected
 * into the screen's ViewModel.
 *
 * @param uiState The [KClass] of the screen's state data class or sealed interface.
 *        This links the side effects implementation to the corresponding @MviScreen.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class MviSideEffects(
    val uiState: KClass<*>
)
