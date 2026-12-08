package com.buildkt.conventions.internal

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.library(alias: String) =
    findLibrary(alias).orElseThrow { IllegalStateException("No library '$alias' in libs.versions.toml") }

internal fun VersionCatalog.bundle(alias: String) =
    findBundle(alias).orElseThrow { IllegalStateException("No bundle '$alias' in libs.versions.toml") }

/**
 * Path of the [layer] module (`domain`, `data`, ...) of the sample app that contains this project,
 * found by walking up from the project's parent: `:samples:<app>:feature:<screen>` and
 * `:samples:<app>:data` both resolve `domain` to `:samples:<app>:domain`.
 * Returns `null` outside a sample app (for example the design-system showcase).
 */
internal fun Project.sampleLayerPath(layer: String): String? =
    generateSequence(parent) { it.parent }
        .firstNotNullOfOrNull { it.childProjects[layer] }
        ?.path
