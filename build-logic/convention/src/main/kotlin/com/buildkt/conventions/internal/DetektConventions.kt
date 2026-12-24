package com.buildkt.conventions.internal

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.withType

/** The module holding the monorepo's architecture rules. */
internal const val DETEKT_RULES_PROJECT = ":library:detekt-rules"

/**
 * Runs the architecture rules from `:library:detekt-rules`, and only those: `./gradlew detekt` (part of `check`)
 * fails on any finding. Reports land in `build/reports/detekt/`.
 *
 * Detekt's own `detekt` task doesn't resolve types, and silently skips the rules that need them. So here it analyses
 * nothing itself and runs [typeResolvedTasks] instead: Detekt's task for each compilation to check. They are named
 * one by one so that the build fails, rather than checking less, if Detekt stops creating one of them.
 *
 * To turn a rule off for a whole module, add a config file to it with `detekt { config.from("detekt.yml") }`.
 */
internal fun Project.configureDetekt(vararg typeResolvedTasks: String) {
    pluginManager.apply("dev.detekt")

    extensions.configure<DetektExtension> {
        disableDefaultRuleSets.set(true)
        // Turns the rules on: their defaults are in the rules jar (`config/config.yml`)
        buildUponDefaultConfig.set(true)
        source.setFrom()
    }
    dependencies { add("detektPlugins", project(DETEKT_RULES_PROJECT)) }

    tasks.withType<Detekt>().configureEach {
        // KSP, Hilt and Compose resources output
        exclude { it.file.invariantSeparatorsPath.contains("/build/generated/") }
    }
    tasks.named<Detekt>("detekt") { dependsOn(typeResolvedTasks) }
}
