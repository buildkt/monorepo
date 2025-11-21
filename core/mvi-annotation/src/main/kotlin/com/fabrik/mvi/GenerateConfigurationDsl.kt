package com.fabrik.mvi

/**
 * Generates a full, type-safe DSL builder hierarchy for the annotated Configuration data class.
 * This annotation is read by a KSP processor to automate the creation of navigation graph builders.
 *
 * The annotated class MUST be a `data class` and follow a specific structure.
 *
 * ### Structure Rules:
 * 1.  It MUST have a `route: String` as parameter. This defines the navigation destination.
 * 2.  The remaining parameters can be one of two types:
 *     - **Simple Screen:** A single `sideEffects` property, which is a data class containing the [SideEffect]s for that screen.
 *     - **Aggregate Screen:** A set of properties that are themselves other `Configuration` data classes, allowing you to compose multiple screens into a larger flow.
 *
 * ### Example: Simple Screen Configuration
 * For a standalone screen like "Buyer Info", the configuration contains the route and its specific side effects.
 * ```
 * data class BuyerInfoConfiguration(
 *   val route: String,
 *   val sideEffects: BuyerInfoSideEffects,
 * )
 * data class BuyerInfoSideEffects(
 *   val saveBuyerInfo: SideEffect<...> = ...,
 *   val onSaveSuccess: SideEffect<...> = ...•)
 * )
 * ```
 *
 * ### Example: Aggregate Screen Configuration
 * For a flow that combines multiple screens, like "Billing Info", the configuration aggregates the configurations of its child screens.
 * ```
 * data class BillingInfoConfiguration(
 *     val route: String,
 *     val buyerInfoScreen: BuyerInfoConfiguration,
 *     val buyerScreen: BuyerInfoConfiguration,
 * )
 * ```
 *
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class GenerateConfigurationDsl
