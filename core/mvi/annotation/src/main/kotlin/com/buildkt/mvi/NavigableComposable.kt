package com.buildkt.mvi

import kotlin.reflect.KClass

/**
 * Associates a Composable screen with its MVI Reducer, enabling automatic
 * NavGraphBuilder extension function generation.
 *
 * This annotation should be placed on the main @Composable function for a screen.
 *
 * @param reducer The Reducer class responsible for the screen's business logic.
 *                The processor will infer the generated ViewModel name from this class.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
annotation class NavigableComposable(
    val reducer: KClass<*>
)
