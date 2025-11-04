package com.fabrik.config

/**
 * Generates a full DSL builder hierarchy for the annotated Configuration data class.
 * The annotated class must be a data class.
 * Its properties (e.g., 'presentation', 'domain') must also be data classes.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class GenerateConfigurationDsl
