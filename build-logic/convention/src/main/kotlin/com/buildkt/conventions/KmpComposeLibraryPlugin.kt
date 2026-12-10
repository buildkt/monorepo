package com.buildkt.conventions

import com.buildkt.conventions.internal.configureKmpCompose
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Compose Multiplatform library under `library/` (Android + desktop), such as the design system.
 *
 * Spike (2026-12-09): see `docs/plans/2026-12-09-compose-multiplatform-feasibility.md`.
 */
class KmpComposeLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        configureKmpCompose()
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")
    }
}
